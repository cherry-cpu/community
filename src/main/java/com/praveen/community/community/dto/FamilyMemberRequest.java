package com.praveen.community.community.dto;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Family-member creation request.
 */
@Getter
@Setter
public class FamilyMemberRequest {
    @NotBlank
    @Size(max = 150)
    private String fullName;

    @NotBlank
    @Size(max = 50)
    private String relationship;

    @Size(max = 30)
    private String phoneNumber;
}
