package com.enterprise.knowledge.controller;

import com.enterprise.knowledge.dto.ChatRequest;
import com.enterprise.knowledge.dto.ChatResponse;
import com.enterprise.knowledge.security.UserPrincipal;
import com.enterprise.knowledge.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
@Tag(name = "Chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    @Operation(summary = "Answer a question using semantically retrieved document context")
    public ChatResponse chat(@AuthenticationPrincipal UserPrincipal principal,
                             @Valid @RequestBody ChatRequest request) {
        return chatService.chat(principal.getId(), request);
    }
}
