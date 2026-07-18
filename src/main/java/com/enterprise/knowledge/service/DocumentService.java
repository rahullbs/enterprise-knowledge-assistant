package com.enterprise.knowledge.service;

import com.enterprise.knowledge.dto.DocumentResponse;
import com.enterprise.knowledge.entity.Document;
import com.enterprise.knowledge.entity.User;
import com.enterprise.knowledge.exception.ResourceNotFoundException;
import com.enterprise.knowledge.exception.StorageException;
import com.enterprise.knowledge.mapper.DocumentMapper;
import com.enterprise.knowledge.messaging.KafkaDocumentEventPublisher;
import com.enterprise.knowledge.repository.DocumentRepository;
import com.enterprise.knowledge.repository.UserRepository;
import com.enterprise.knowledge.storage.StorageService;
import com.enterprise.knowledge.util.ChecksumService;
import com.enterprise.knowledge.validation.DocumentUploadValidator;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;
    private final DocumentUploadValidator documentUploadValidator;
    private final ChecksumService checksumService;
    private final DocumentMapper documentMapper;
    private final KafkaDocumentEventPublisher kafkaDocumentEventPublisher;

    public DocumentService(DocumentRepository documentRepository, UserRepository userRepository,
                           StorageService storageService, DocumentUploadValidator documentUploadValidator,
                           ChecksumService checksumService, DocumentMapper documentMapper,
                           KafkaDocumentEventPublisher kafkaDocumentEventPublisher) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.documentUploadValidator = documentUploadValidator;
        this.checksumService = checksumService;
        this.documentMapper = documentMapper;
        this.kafkaDocumentEventPublisher = kafkaDocumentEventPublisher;
    }

    @Transactional
    public DocumentResponse upload(UUID ownerId, MultipartFile file) {
        DocumentUploadValidator.ValidatedDocument validated = documentUploadValidator.validate(file);
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("The authenticated user no longer exists."));
        String checksum = calculateChecksum(file);
        String storageKey = "documents/" + ownerId + "/" + UUID.randomUUID() + "-" + validated.filename();

        try (InputStream input = file.getInputStream()) {
            storageService.upload(new StorageService.StorageObject(storageKey, validated.contentType(), file.getSize(), input));
        } catch (IOException exception) {
            throw new StorageException("The uploaded document could not be read for storage.", exception);
        }

        Document document = new Document(owner, validated.filename(), validated.contentType(), storageKey, file.getSize(), checksum);
        try {
            Document saved = documentRepository.saveAndFlush(document);
            kafkaDocumentEventPublisher.publishDocumentUploaded(saved.getId());
            return documentMapper.toResponse(saved);
        } catch (RuntimeException exception) {
            cleanupUncommittedObject(storageKey, exception);
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocument(UUID ownerId, UUID documentId) {
        return documentRepository.findByIdAndOwnerId(documentId, ownerId)
                .map(documentMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found."));
    }

    private String calculateChecksum(MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            return checksumService.sha256(input);
        } catch (IOException exception) {
            throw new StorageException("The uploaded document could not be read for validation.", exception);
        }
    }

    private void cleanupUncommittedObject(String storageKey, RuntimeException originalException) {
        try {
            storageService.delete(storageKey);
        } catch (StorageException cleanupException) {
            originalException.addSuppressed(cleanupException);
        }
    }
}
