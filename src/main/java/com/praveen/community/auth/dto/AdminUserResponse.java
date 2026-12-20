package com.praveen.community.auth.dto;

import com.praveen.community.auth.entity.UserRole;

import java.util.UUID;

public record AdminUserResponse(
        UUID id,
        UUID tenantId,
        String communityName,
        String fullName,
        String email,
        String phoneNumber,
        UUID villaId,
        String villaNumber,
        UserRole role,
        boolean enabled
) {
}
