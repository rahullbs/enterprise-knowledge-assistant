package com.enterprise.knowledge.repository;

import com.enterprise.knowledge.exception.EmbeddingException;
import com.enterprise.knowledge.retrieval.VectorSearchCriteria;
import com.enterprise.knowledge.retrieval.VectorSearchHit;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentVectorRepository {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public DocumentVectorRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
    }

    public void store(UUID chunkId, float[] embedding) {
        int updated = jdbcTemplate.update(
                "UPDATE document_chunks SET embedding = CAST(? AS vector) WHERE id = ?",
                toVectorLiteral(embedding), chunkId);
        if (updated != 1) {
            throw new EmbeddingException("Embedding persistence could not locate its document chunk.");
        }
    }

    public List<VectorSearchHit> search(UUID ownerId, float[] embedding, VectorSearchCriteria criteria) {
        StringBuilder sql = new StringBuilder("""
                SELECT c.id AS chunk_id, c.document_id, c.chunk_index, c.content,
                       d.original_filename, d.content_type,
                       1.0 - (c.embedding <=> CAST(:queryVector AS vector)) AS similarity
                FROM document_chunks c
                JOIN documents d ON d.id = c.document_id
                WHERE d.owner_id = :ownerId
                  AND d.status = 'READY'
                  AND c.embedding IS NOT NULL
                  AND 1.0 - (c.embedding <=> CAST(:queryVector AS vector)) >= :threshold
                """);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("queryVector", toVectorLiteral(embedding))
                .addValue("ownerId", ownerId)
                .addValue("threshold", criteria.similarityThreshold())
                .addValue("limit", criteria.topK());

        appendDocumentFilter(sql, parameters, criteria.documentIds());
        appendContentTypeFilter(sql, parameters, criteria.contentTypes());
        appendCreatedAtFilter(sql, parameters, "createdFrom", ">=", criteria.createdFrom());
        appendCreatedAtFilter(sql, parameters, "createdTo", "<=", criteria.createdTo());
        sql.append(" ORDER BY c.embedding <=> CAST(:queryVector AS vector), c.id LIMIT :limit");
        return namedParameterJdbcTemplate.query(sql.toString(), parameters, this::mapSearchHit);
    }

    private void appendDocumentFilter(StringBuilder sql, MapSqlParameterSource parameters, List<UUID> documentIds) {
        if (!documentIds.isEmpty()) {
            sql.append(" AND d.id IN (:documentIds)");
            parameters.addValue("documentIds", documentIds);
        }
    }

    private void appendContentTypeFilter(StringBuilder sql, MapSqlParameterSource parameters, List<String> contentTypes) {
        if (!contentTypes.isEmpty()) {
            sql.append(" AND d.content_type IN (:contentTypes)");
            parameters.addValue("contentTypes", contentTypes);
        }
    }

    private void appendCreatedAtFilter(StringBuilder sql, MapSqlParameterSource parameters, String name, String operator,
                                       Instant value) {
        if (value != null) {
            sql.append(" AND d.created_at ").append(operator).append(" :").append(name);
            parameters.addValue(name, value);
        }
    }

    private VectorSearchHit mapSearchHit(ResultSet resultSet, int rowNumber) throws SQLException {
        return new VectorSearchHit(resultSet.getObject("chunk_id", UUID.class),
                resultSet.getObject("document_id", UUID.class), resultSet.getInt("chunk_index"),
                resultSet.getString("content"), resultSet.getString("original_filename"),
                resultSet.getString("content_type"), resultSet.getDouble("similarity"));
    }

    private String toVectorLiteral(float[] embedding) {
        StringBuilder value = new StringBuilder("[");
        for (int index = 0; index < embedding.length; index++) {
            if (!Float.isFinite(embedding[index])) {
                throw new EmbeddingException("Embedding data contains a non-finite value.");
            }
            if (index > 0) {
                value.append(',');
            }
            value.append(Float.toString(embedding[index]));
        }
        return value.append(']').toString();
    }
}
