package com.praveen.community.community.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * Villa response.
 */
@Getter
@AllArgsConstructor
public class VillaResponse {
    private final UUID id;
    private final String villaNumber;
    private final boolean active;
}
