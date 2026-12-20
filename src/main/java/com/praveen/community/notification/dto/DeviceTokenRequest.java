package com.praveen.community.notification.dto;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Device token registration request.
 */
@Getter
@Setter
public class DeviceTokenRequest {
    @NotBlank
    @Size(max = 500)
    private String token;
}
