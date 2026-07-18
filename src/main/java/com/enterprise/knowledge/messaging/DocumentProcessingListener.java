package com.enterprise.knowledge.messaging;

import com.enterprise.knowledge.service.DocumentProcessingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DocumentProcessingListener {

    private final DocumentProcessingService documentProcessingService;

    public DocumentProcessingListener(DocumentProcessingService documentProcessingService) {
        this.documentProcessingService = documentProcessingService;
    }

    @KafkaListener(topics = "${application.messaging.document-uploaded-topic}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void onDocumentUploaded(DocumentUploadedEvent event) {
        documentProcessingService.process(event.documentId());
    }
}
