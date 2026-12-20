package com.praveen.community.auth.dto;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;

/**
 * Refresh-token rotation request.
 */
@Getter
@Setter
public class RefreshTokenRequest {
    @NotBlank
    private String refreshToken;
}
