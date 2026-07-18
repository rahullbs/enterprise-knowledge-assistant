package com.enterprise.knowledge.controller;

import com.enterprise.knowledge.dto.DocumentResponse;
import com.enterprise.knowledge.security.UserPrincipal;
import com.enterprise.knowledge.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/documents")
@Tag(name = "Documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Upload a PDF, DOCX, or TXT document for asynchronous processing")
    public DocumentResponse upload(@AuthenticationPrincipal UserPrincipal principal,
                                   @RequestPart("file") MultipartFile file) {
        return documentService.upload(principal.getId(), file);
    }

    @GetMapping("/{documentId}")
    @Operation(summary = "Get metadata for an uploaded document")
    public DocumentResponse getDocument(@AuthenticationPrincipal UserPrincipal principal,
                                        @PathVariable UUID documentId) {
        return documentService.getDocument(principal.getId(), documentId);
    }
}
