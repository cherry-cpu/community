package com.praveen.community.community.dto;

import com.praveen.community.auth.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * Safe user profile response.
 */
@Getter
@AllArgsConstructor
public class ProfileResponse {
    private final UUID id;
    private final String email;
    private final String fullName;
    private final String phoneNumber;
    private final UUID villaId;
    private final UserRole role;
}
