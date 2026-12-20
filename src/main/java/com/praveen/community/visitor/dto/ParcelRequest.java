package com.praveen.community.visitor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ParcelRequest {
    @NotBlank
    @Size(max = 100)
    private String courierName;

    @Size(max = 150)
    private String trackingReference;

    private UUID residentId;
    private UUID villaId;
    private String villaNumber;
}
