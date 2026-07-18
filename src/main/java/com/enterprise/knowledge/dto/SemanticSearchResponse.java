package com.enterprise.knowledge.dto;

import java.util.List;

public record SemanticSearchResponse(String query, int resultCount, List<SemanticSearchResult> results) {
}
