package com.enterprise.knowledge.mapper;

import com.enterprise.knowledge.dto.DocumentResponse;
import com.enterprise.knowledge.entity.Document;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {

    public DocumentResponse toResponse(Document document) {
        return new DocumentResponse(document.getId(), document.getOriginalFilename(), document.getContentType(),
                document.getSizeBytes(), document.getChecksumSha256(), document.getStatus(), document.getCreatedAt());
    }
}
