CREATE TABLE document_chunks (
    id UUID PRIMARY KEY,
    document_id UUID NOT NULL,
    chunk_index INTEGER NOT NULL,
    content TEXT NOT NULL,
    character_count INTEGER NOT NULL,
    token_estimate INTEGER NOT NULL,
    embedding vector(1024),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_document_chunks_document_index UNIQUE (document_id, chunk_index),
    CONSTRAINT fk_document_chunks_document FOREIGN KEY (document_id) REFERENCES documents (id) ON DELETE CASCADE,
    CONSTRAINT chk_document_chunks_character_count CHECK (character_count > 0),
    CONSTRAINT chk_document_chunks_token_estimate CHECK (token_estimate > 0)
);

CREATE INDEX idx_document_chunks_document_index ON document_chunks (document_id, chunk_index);
CREATE INDEX idx_document_chunks_embedding_hnsw ON document_chunks
    USING hnsw (embedding vector_cosine_ops) WHERE embedding IS NOT NULL;
