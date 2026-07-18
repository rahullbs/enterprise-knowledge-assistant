package com.enterprise.knowledge.embedding;

import static org.assertj.core.api.Assertions.assertThat;

import com.enterprise.knowledge.config.ApplicationProperties;
import org.junit.jupiter.api.Test;

class SentenceAwareTextChunkerTest {

    @Test
    void createsOrderedOverlappingChunksWithoutEmptyContent() {
        SentenceAwareTextChunker chunker = new SentenceAwareTextChunker(properties(60, 15));
        String text = "First sentence introduces the topic. Second sentence adds important detail. "
                + "Third sentence provides a useful conclusion for the reader.";

        var chunks = chunker.chunk(text);

        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks).allSatisfy(chunk -> assertThat(chunk.content()).isNotBlank());
        assertThat(chunks).extracting(TextChunker.TextChunk::index).startsWith(0, 1);
        assertThat(chunks.get(1).content()).contains("detail");
    }

    private ApplicationProperties properties(int chunkSize, int overlap) {
        return new ApplicationProperties(
                new ApplicationProperties.Storage("bucket", "ap-south-1", "", false),
                new ApplicationProperties.Ai("ap-south-1", "chat", "embedding", 1024, chunkSize, overlap, 1024, 0.2),
                new ApplicationProperties.Search(5, 0.7),
                new ApplicationProperties.Cache(300, 300, 1800),
                new ApplicationProperties.Security(new ApplicationProperties.Jwt("issuer",
                        "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=", 900, 3600)),
                new ApplicationProperties.Messaging("uploaded", "extracted"));
    }
}
