package com.enterprise.knowledge.cache;

import com.enterprise.knowledge.entity.UserRole;
import java.time.Instant;
import java.util.UUID;

public record UserSession(UUID userId, String email, UserRole role, Instant accessTokenExpiresAt) {
}
