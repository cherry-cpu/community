package com.praveen.community.community.dto;

import java.util.UUID;

public record CommunityResponse(
        UUID id,
        String name,
        String code,
        String city,
        String address,
        boolean active
) {
}

