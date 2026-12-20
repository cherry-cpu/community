package com.praveen.community.community.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * Family-member response.
 */
@Getter
@AllArgsConstructor
public class FamilyMemberResponse {
    private final UUID id;
    private final String fullName;
    private final String relationship;
    private final String phoneNumber;
}
