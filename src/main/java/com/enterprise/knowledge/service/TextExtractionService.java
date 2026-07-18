package com.enterprise.knowledge.service;

import com.enterprise.knowledge.exception.TextExtractionException;
import java.io.IOException;
import java.io.InputStream;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TextExtractionService {

    private static final int MAX_EXTRACTED_CHARACTERS = 10_000_000;
    private final Tika tika = new Tika();

    public String extract(InputStream document) {
        try {
            String text = tika.parseToString(document).replace('\u0000', ' ').trim();
            if (!StringUtils.hasText(text)) {
                throw new TextExtractionException("The document does not contain extractable text.");
            }
            if (text.length() > MAX_EXTRACTED_CHARACTERS) {
                throw new TextExtractionException("The extracted document text exceeds the processing limit.");
            }
            return text;
        } catch (IOException | TikaException exception) {
            throw new TextExtractionException("The document text could not be extracted.", exception);
        }
    }
}
