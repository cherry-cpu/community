package com.praveen.community.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Email or mobile-number and password login request.
 */
@Getter
@Setter
public class LoginRequest {
    private String identifier;
    private String email;
    private String phoneNumber;

    @NotBlank
    private String password;

    @AssertTrue(message = "Email or mobile number is required")
    public boolean isIdentifierProvided() {
        return resolveIdentifier() != null;
    }

    public String resolveIdentifier() {
        for (String candidate : new String[]{identifier, email, phoneNumber}) {
            if (candidate != null && !candidate.trim().isEmpty()) {
                return candidate.trim();
            }
        }
        return null;
    }
}
