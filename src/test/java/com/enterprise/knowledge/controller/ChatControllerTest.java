package com.enterprise.knowledge.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.enterprise.knowledge.dto.ChatRequest;
import com.enterprise.knowledge.dto.ChatResponse;
import com.enterprise.knowledge.entity.User;
import com.enterprise.knowledge.entity.UserRole;
import com.enterprise.knowledge.security.UserPrincipal;
import com.enterprise.knowledge.service.ChatService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private ChatService chatService;

    @Test
    void delegatesAnAuthenticatedQuestionToTheChatService() {
        ChatController controller = new ChatController(chatService);
        UUID userId = UUID.randomUUID();
        User user = new User("user@example.test", "hash", UserRole.USER);
        ReflectionTestUtils.setField(user, "id", userId);
        UserPrincipal principal = UserPrincipal.from(user);
        ChatRequest request = new ChatRequest("What is our policy?", null, null, List.of(), List.of(), null, null);
        ChatResponse expected = new ChatResponse("The policy is documented. [1]", List.of());
        when(chatService.chat(eq(userId), eq(request))).thenReturn(expected);

        ChatResponse response = controller.chat(principal, request);

        assertThat(response).isEqualTo(expected);
        verify(chatService).chat(userId, request);
    }
}
