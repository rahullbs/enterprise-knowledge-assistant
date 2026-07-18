package com.enterprise.knowledge.service;

import com.enterprise.knowledge.entity.Document;
import com.enterprise.knowledge.entity.DocumentStatus;
import com.enterprise.knowledge.entity.DocumentText;
import com.enterprise.knowledge.exception.ResourceNotFoundException;
import com.enterprise.knowledge.exception.TextExtractionException;
import com.enterprise.knowledge.messaging.KafkaDocumentEventPublisher;
import com.enterprise.knowledge.repository.DocumentRepository;
import com.enterprise.knowledge.repository.DocumentTextRepository;
import com.enterprise.knowledge.storage.StorageService;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentProcessingService {

    private final DocumentRepository documentRepository;
    private final DocumentTextRepository documentTextRepository;
    private final StorageService storageService;
    private final TextExtractionService textExtractionService;
    private final KafkaDocumentEventPublisher eventPublisher;

    public DocumentProcessingService(DocumentRepository documentRepository, DocumentTextRepository documentTextRepository,
                                     StorageService storageService, TextExtractionService textExtractionService,
                                     KafkaDocumentEventPublisher eventPublisher) {
        this.documentRepository = documentRepository;
        this.documentTextRepository = documentTextRepository;
        this.storageService = storageService;
        this.textExtractionService = textExtractionService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void process(UUID documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document processing event references no document."));
        if (document.getStatus() == DocumentStatus.READY || document.getStatus() == DocumentStatus.FAILED) {
            return;
        }

        DocumentText existingText = documentTextRepository.findByDocumentId(documentId).orElse(null);
        if (existingText != null) {
            eventPublisher.publishDocumentTextExtracted(documentId, existingText.getId());
            return;
        }

        document.markProcessing();
        try (InputStream input = storageService.download(document.getStorageKey())) {
            String extractedText = textExtractionService.extract(input);
            DocumentText savedText = documentTextRepository.save(new DocumentText(document, extractedText));
            eventPublisher.publishDocumentTextExtracted(documentId, savedText.getId());
        } catch (TextExtractionException exception) {
            document.markFailed(truncateError(exception.getMessage()));
        } catch (java.io.IOException exception) {
            document.markFailed("The stored document stream could not be closed cleanly.");
        }
    }

    private String truncateError(String message) {
        if (message == null) {
            return "Document processing failed.";
        }
        return message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
