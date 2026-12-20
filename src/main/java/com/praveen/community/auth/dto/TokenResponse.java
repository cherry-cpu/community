package com.praveen.community.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * Access and refresh tokens returned after authentication, along with role and community context.
 */
@Getter
@AllArgsConstructor
public class TokenResponse {
    private final String accessToken;
    private final String refreshToken;
    private final String tokenType;
    private final long expiresIn;
    private final UUID tenantId;
    private final UUID userId;
    private final String fullName;
    private final String role;
    private final String communityName;

    public TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, UUID tenantId) {
        this(accessToken, refreshToken, tokenType, expiresIn, tenantId, null, null, null, null);
    }
}
