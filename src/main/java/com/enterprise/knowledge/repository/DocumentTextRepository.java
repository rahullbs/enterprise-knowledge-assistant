package com.enterprise.knowledge.repository;

import com.enterprise.knowledge.entity.DocumentText;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentTextRepository extends JpaRepository<DocumentText, UUID> {

    Optional<DocumentText> findByDocumentId(UUID documentId);
}
