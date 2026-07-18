package com.enterprise.knowledge.service;

import com.enterprise.knowledge.config.ApplicationProperties;
import com.enterprise.knowledge.cache.SessionCacheService;
import com.enterprise.knowledge.cache.UserSession;
import com.enterprise.knowledge.dto.AuthResponse;
import com.enterprise.knowledge.dto.LoginRequest;
import com.enterprise.knowledge.dto.RefreshTokenRequest;
import com.enterprise.knowledge.dto.RegisterRequest;
import com.enterprise.knowledge.entity.RefreshToken;
import com.enterprise.knowledge.entity.User;
import com.enterprise.knowledge.entity.UserRole;
import com.enterprise.knowledge.exception.InvalidRefreshTokenException;
import com.enterprise.knowledge.exception.ResourceConflictException;
import com.enterprise.knowledge.repository.RefreshTokenRepository;
import com.enterprise.knowledge.repository.UserRepository;
import com.enterprise.knowledge.security.JwtTokenService;
import com.enterprise.knowledge.util.TokenHashingService;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final TokenHashingService tokenHashingService;
    private final ApplicationProperties.Jwt jwtProperties;
    private final SessionCacheService sessionCacheService;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       JwtTokenService jwtTokenService, TokenHashingService tokenHashingService,
                       ApplicationProperties applicationProperties, SessionCacheService sessionCacheService) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.tokenHashingService = tokenHashingService;
        this.jwtProperties = applicationProperties.security().jwt();
        this.sessionCacheService = sessionCacheService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResourceConflictException("An account already exists for this email address.");
        }
        User user = userRepository.save(new User(email, passwordEncoder.encode(request.password()), UserRole.USER));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user could not be loaded."));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        Instant now = Instant.now();
        RefreshToken existing = refreshTokenRepository.findByTokenHash(tokenHashingService.sha256(request.refreshToken()))
                .filter(token -> token.isActiveAt(now))
                .orElseThrow(InvalidRefreshTokenException::new);
        existing.revoke(now);
        return issueTokens(existing.getUser());
    }

    private AuthResponse issueTokens(User user) {
        JwtTokenService.AccessToken accessToken = jwtTokenService.createAccessToken(user);
        String rawRefreshToken = generateRefreshToken();
        Instant refreshTokenExpiry = Instant.now().plusSeconds(jwtProperties.refreshTokenTtlSeconds());
        refreshTokenRepository.save(new RefreshToken(user, tokenHashingService.sha256(rawRefreshToken), refreshTokenExpiry));
        AuthResponse response = new AuthResponse(accessToken.value(), rawRefreshToken, "Bearer", accessToken.expiresAt(),
                user.getId(), user.getEmail(), user.getRole());
        sessionCacheService.store(new UserSession(user.getId(), user.getEmail(), user.getRole(), accessToken.expiresAt()));
        return response;
    }

    private String generateRefreshToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
