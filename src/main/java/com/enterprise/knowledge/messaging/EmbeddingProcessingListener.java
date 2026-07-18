package com.enterprise.knowledge.messaging;

import com.enterprise.knowledge.service.EmbeddingProcessingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmbeddingProcessingListener {

    private final EmbeddingProcessingService embeddingProcessingService;

    public EmbeddingProcessingListener(EmbeddingProcessingService embeddingProcessingService) {
        this.embeddingProcessingService = embeddingProcessingService;
    }

    @KafkaListener(topics = "${application.messaging.document-text-extracted-topic}", groupId = "embedding-generator")
    public void onDocumentTextExtracted(DocumentTextExtractedEvent event) {
        embeddingProcessingService.process(event.documentId());
    }
}
