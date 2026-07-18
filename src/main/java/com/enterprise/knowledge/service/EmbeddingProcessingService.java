package com.enterprise.knowledge.service;

import com.enterprise.knowledge.embedding.EmbeddingService;
import com.enterprise.knowledge.embedding.TextChunker;
import com.enterprise.knowledge.cache.CacheInvalidationService;
import com.enterprise.knowledge.entity.Document;
import com.enterprise.knowledge.entity.DocumentChunk;
import com.enterprise.knowledge.entity.DocumentStatus;
import com.enterprise.knowledge.entity.DocumentText;
import com.enterprise.knowledge.exception.ResourceNotFoundException;
import com.enterprise.knowledge.repository.DocumentChunkRepository;
import com.enterprise.knowledge.repository.DocumentRepository;
import com.enterprise.knowledge.repository.DocumentTextRepository;
import com.enterprise.knowledge.repository.DocumentVectorRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmbeddingProcessingService {

    private final DocumentRepository documentRepository;
    private final DocumentTextRepository documentTextRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final DocumentVectorRepository documentVectorRepository;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;
    private final CacheInvalidationService cacheInvalidationService;

    public EmbeddingProcessingService(DocumentRepository documentRepository, DocumentTextRepository documentTextRepository,
                                      DocumentChunkRepository documentChunkRepository,
                                      DocumentVectorRepository documentVectorRepository, TextChunker textChunker,
                                      EmbeddingService embeddingService, CacheInvalidationService cacheInvalidationService) {
        this.documentRepository = documentRepository;
        this.documentTextRepository = documentTextRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.documentVectorRepository = documentVectorRepository;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
        this.cacheInvalidationService = cacheInvalidationService;
    }

    @Transactional
    public void process(UUID documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Embedding event references no document."));
        if (document.getStatus() == DocumentStatus.READY || document.getStatus() == DocumentStatus.FAILED) {
            return;
        }
        DocumentText documentText = documentTextRepository.findByDocumentId(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Embedding event references no extracted text."));

        document.markProcessing();
        documentChunkRepository.deleteByDocumentId(documentId);
        List<TextChunker.TextChunk> chunks = textChunker.chunk(documentText.getExtractedText());
        if (chunks.isEmpty()) {
            throw new IllegalStateException("Extracted document text did not produce any chunks.");
        }

        for (TextChunker.TextChunk chunk : chunks) {
            DocumentChunk savedChunk = documentChunkRepository.saveAndFlush(
                    new DocumentChunk(document, chunk.index(), chunk.content()));
            documentVectorRepository.store(savedChunk.getId(), embeddingService.embed(chunk.content()));
        }
        document.markReady();
        cacheInvalidationService.invalidateRetrievalCaches();
    }
}
