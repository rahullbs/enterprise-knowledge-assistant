package com.enterprise.knowledge.controller;

import com.enterprise.knowledge.dto.SemanticSearchRequest;
import com.enterprise.knowledge.dto.SemanticSearchResponse;
import com.enterprise.knowledge.security.UserPrincipal;
import com.enterprise.knowledge.service.SemanticSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
@Tag(name = "Search")
public class SemanticSearchController {

    private final SemanticSearchService semanticSearchService;

    public SemanticSearchController(SemanticSearchService semanticSearchService) {
        this.semanticSearchService = semanticSearchService;
    }

    @PostMapping
    @Operation(summary = "Search the authenticated user's ready documents by semantic similarity")
    public SemanticSearchResponse search(@AuthenticationPrincipal UserPrincipal principal,
                                        @Valid @RequestBody SemanticSearchRequest request) {
        return semanticSearchService.search(principal.getId(), request);
    }
}
