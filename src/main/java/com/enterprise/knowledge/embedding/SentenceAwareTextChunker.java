package com.enterprise.knowledge.embedding;

import com.enterprise.knowledge.config.ApplicationProperties;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SentenceAwareTextChunker implements TextChunker {

    private final int chunkSize;
    private final int overlap;

    public SentenceAwareTextChunker(ApplicationProperties applicationProperties) {
        this.chunkSize = applicationProperties.ai().chunkSize();
        this.overlap = applicationProperties.ai().chunkOverlap();
        if (chunkSize <= 0 || overlap < 0 || overlap >= chunkSize) {
            throw new IllegalArgumentException("Document chunk configuration is invalid.");
        }
    }

    @Override
    public List<TextChunk> chunk(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        List<TextChunk> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = findChunkEnd(text, start);
            String content = text.substring(start, end).trim();
            if (!content.isEmpty()) {
                chunks.add(new TextChunk(chunks.size(), content));
            }
            if (end == text.length()) {
                break;
            }
            start = Math.max(start + 1, end - overlap);
            while (start < text.length() && Character.isWhitespace(text.charAt(start))) {
                start++;
            }
        }
        return List.copyOf(chunks);
    }

    private int findChunkEnd(String text, int start) {
        int candidateEnd = Math.min(start + chunkSize, text.length());
        if (candidateEnd == text.length()) {
            return candidateEnd;
        }
        int minimumBreakPosition = start + (chunkSize / 2);
        for (int index = candidateEnd; index >= minimumBreakPosition; index--) {
            char character = text.charAt(index - 1);
            if (character == '.' || character == '!' || character == '?' || Character.isWhitespace(character)) {
                return index;
            }
        }
        return candidateEnd;
    }
}
