package com.enterprise.knowledge.embedding;

import java.util.List;

public interface TextChunker {

    List<TextChunk> chunk(String text);

    record TextChunk(int index, String content) { }
}
