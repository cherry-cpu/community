package com.praveen.community.auth.service;

import com.praveen.community.auth.dto.LoginRequest;
import com.praveen.community.auth.dto.RefreshTokenRequest;
import com.praveen.community.auth.dto.RegisterRequest;
import com.praveen.community.auth.dto.TokenResponse;
import com.praveen.community.auth.entity.RefreshToken;
import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.entity.UserRole;
import com.praveen.community.auth.exception.AuthenticationException;
import com.praveen.community.auth.repository.RefreshTokenRepository;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.entity.Community;
import com.praveen.community.community.repository.CommunityRepository;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Handles credential verification (email or mobile), resident registration, and refresh-token rotation.
 */
@Service
public class AuthenticationService {
    private final UserAccountRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final VillaRepository villaRepository;
    private final CommunityRepository communityRepository;

    public AuthenticationService(UserAccountRepository userRepository,
                                 RefreshTokenRepository refreshTokenRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService) {
        this(userRepository, refreshTokenRepository, passwordEncoder, jwtService, null, null);
    }

    public AuthenticationService(UserAccountRepository userRepository,
                                 RefreshTokenRepository refreshTokenRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService,
                                 VillaRepository villaRepository) {
        this(userRepository, refreshTokenRepository, passwordEncoder, jwtService, villaRepository, null);
    }

    @Autowired
    public AuthenticationService(UserAccountRepository userRepository,
                                 RefreshTokenRepository refreshTokenRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService,
                                 VillaRepository villaRepository,
                                 CommunityRepository communityRepository) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.villaRepository = villaRepository;
        this.communityRepository = communityRepository;
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        String identifier = request.resolveIdentifier();
        if (identifier == null) {
            throw new AuthenticationException();
        }
        UserAccount user = findUserByEmailOrPhone(tenantId, identifier)
                .filter(UserAccount::isEnabled)
                .filter(account -> passwordEncoder.matches(request.getPassword(), account.getPasswordHash()))
                .orElseThrow(AuthenticationException::new);
        return issueTokens(user);
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String normalizedPhone = normalizePhone(request.getPhoneNumber());
        if (normalizedPhone.isEmpty()) {
            throw new IllegalArgumentException("Valid mobile number is required");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        if (userRepository.existsByTenantIdAndPhoneNumber(tenantId, normalizedPhone)) {
            throw new IllegalArgumentException("An account with this mobile number already exists in this community");
        }

        UUID villaId = null;
        if (request.getVillaNumber() != null && !request.getVillaNumber().trim().isEmpty() && villaRepository != null) {
            villaId = villaRepository.findByTenantIdAndVillaNumberIgnoreCase(tenantId, request.getVillaNumber().trim())
                    .orElseThrow(() -> new IllegalArgumentException("Villa number not found in this community"))
                    .getId();
        }

        UserAccount account = new UserAccount();
        account.setTenantId(tenantId);
        account.setFullName(request.getFullName().trim());
        account.setEmail(normalizedEmail);
        account.setPhoneNumber(normalizedPhone);
        account.setVillaId(villaId);
        account.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        account.setRole(request.getRole() != null ? request.getRole() : UserRole.RESIDENT);
        account.setEnabled(true);
        UserAccount saved = userRepository.save(account);
        return issueTokens(saved);
    }

    private Optional<UserAccount> findUserByEmailOrPhone(UUID tenantId, String identifier) {
        if (identifier.contains("@")) {
            return userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, identifier);
        }
        Optional<UserAccount> byExactPhone = userRepository.findFirstByTenantIdAndPhoneNumber(tenantId, identifier);
        if (byExactPhone.isPresent()) {
            return byExactPhone;
        }
        String normalizedPhone = normalizePhone(identifier);
        if (!normalizedPhone.isEmpty() && !normalizedPhone.equals(identifier)) {
            Optional<UserAccount> byNormalized = userRepository.findFirstByTenantIdAndPhoneNumber(tenantId, normalizedPhone);
            if (byNormalized.isPresent()) {
                return byNormalized;
            }
        }
        return userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, identifier);
    }

    private String normalizePhone(String rawPhone) {
        return rawPhone == null ? "" : rawPhone.trim().replaceAll("[\\s\\-()]", "");
    }

    @Transactional
    public TokenResponse refresh(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash(request.getRefreshToken()))
                .filter(token -> token.getRevokedAt() == null)
                .filter(token -> token.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(AuthenticationException::new);
        if (!TenantContext.requireTenantId().equals(stored.getTenantId())) {
            throw new AuthenticationException();
        }
        stored.setRevokedAt(Instant.now());
        refreshTokenRepository.save(stored);
        UserAccount user = userRepository.findById(stored.getUserId())
                .filter(UserAccount::isEnabled)
                .orElseThrow(AuthenticationException::new);
        return issueTokens(user);
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByTokenHash(hash(request.getRefreshToken()))
                .ifPresent(token -> {
                    if (TenantContext.requireTenantId().equals(token.getTenantId())) {
                        token.setRevokedAt(Instant.now());
                        refreshTokenRepository.save(token);
                    }
                });
    }

    private TokenResponse issueTokens(UserAccount user) {
        String refreshToken = UUID.randomUUID() + UUID.randomUUID().toString();
        RefreshToken stored = new RefreshToken();
        stored.setTokenHash(hash(refreshToken));
        stored.setUserId(user.getId());
        stored.setTenantId(user.getTenantId());
        stored.setExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS));
        refreshTokenRepository.save(stored);
        String communityName = communityRepository == null ? null : communityRepository.findById(user.getTenantId())
                .map(Community::getName)
                .orElse(null);
        return new TokenResponse(
                jwtService.createAccessToken(user),
                refreshToken,
                "Bearer",
                jwtService.getExpirationSeconds(),
                user.getTenantId(),
                user.getId(),
                user.getFullName(),
                user.getRole() != null ? user.getRole().name() : null,
                communityName);
    }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
