package com.enterprise.knowledge.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.enterprise.knowledge.exception.DocumentValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class DocumentUploadValidatorTest {

    private final DocumentUploadValidator validator = new DocumentUploadValidator();

    @Test
    void acceptsPlainTextWithMatchingContentAndExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "notes.txt", "text/plain",
                "Enterprise knowledge is searchable.".getBytes());

        var validated = validator.validate(file);

        assertThat(validated.filename()).isEqualTo("notes.txt");
        assertThat(validated.contentType()).isEqualTo("text/plain");
    }

    @Test
    void rejectsAnUnsupportedFileType() {
        MockMultipartFile file = new MockMultipartFile("file", "payload.exe", "application/octet-stream",
                new byte[]{77, 90, 1, 2, 3});

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(DocumentValidationException.class)
                .hasMessageContaining("Only valid PDF, DOCX, and TXT");
    }
}
