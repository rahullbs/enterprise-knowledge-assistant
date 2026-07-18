package com.enterprise.knowledge.dto;

import com.enterprise.knowledge.entity.UserRole;
import java.time.Instant;
import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Instant accessTokenExpiresAt,
        UUID userId,
        String email,
        UserRole role) {
}
