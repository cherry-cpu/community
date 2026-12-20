package com.praveen.community.community.dto;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Profile fields an authenticated user may update.
 */
@Getter
@Setter
public class ProfileUpdateRequest {
    @NotBlank
    @Size(max = 150)
    private String fullName;

    @Size(max = 30)
    private String phoneNumber;
}
