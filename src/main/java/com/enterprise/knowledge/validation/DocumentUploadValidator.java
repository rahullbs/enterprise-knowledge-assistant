package com.enterprise.knowledge.validation;

import com.enterprise.knowledge.exception.DocumentValidationException;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Component
public class DocumentUploadValidator {

    private static final long MAX_FILE_SIZE_BYTES = 25L * 1024 * 1024;
    private static final Map<String, SupportedDocumentType> CONTENT_TYPES = Map.of(
            "application/pdf", new SupportedDocumentType("application/pdf", ".pdf"),
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            new SupportedDocumentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document", ".docx"),
            "text/plain", new SupportedDocumentType("text/plain", ".txt"));

    private final Tika tika = new Tika();

    public ValidatedDocument validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new DocumentValidationException("A non-empty PDF, DOCX, or TXT file is required.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new DocumentValidationException("Document size must not exceed 25 MiB.");
        }
        String filename = sanitizeFilename(file.getOriginalFilename());
        String detectedContentType = detectContentType(file, filename);
        SupportedDocumentType type = CONTENT_TYPES.get(detectedContentType);
        if (type == null || !filename.toLowerCase(Locale.ROOT).endsWith(type.extension())) {
            throw new DocumentValidationException("Only valid PDF, DOCX, and TXT documents are accepted.");
        }
        return new ValidatedDocument(filename, type.contentType());
    }

    private String sanitizeFilename(String filename) {
        if (!StringUtils.hasText(filename)) {
            throw new DocumentValidationException("The uploaded document must have a filename.");
        }
        String sanitized = StringUtils.cleanPath(filename).replace('\\', '/');
        if (sanitized.contains("..") || sanitized.contains("/") || sanitized.length() > 512) {
            throw new DocumentValidationException("The uploaded document filename is invalid.");
        }
        return sanitized;
    }

    private String detectContentType(MultipartFile file, String filename) {
        try (var input = file.getInputStream()) {
            return tika.detect(input, filename);
        } catch (IOException exception) {
            throw new DocumentValidationException("The uploaded document could not be read.");
        }
    }

    public record ValidatedDocument(String filename, String contentType) { }

    private record SupportedDocumentType(String contentType, String extension) { }
}
