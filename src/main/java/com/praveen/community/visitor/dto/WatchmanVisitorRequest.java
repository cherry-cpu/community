package com.praveen.community.visitor.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class WatchmanVisitorRequest {
    private UUID residentId;
    private UUID villaId;
    private String villaNumber;
    private String apartmentDetails;

    @NotBlank
    private String visitorName;
}
