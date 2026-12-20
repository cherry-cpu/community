package com.praveen.community.auth.dto;

import com.praveen.community.auth.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Account creation request used by Super Admin.
 */
@Getter
@Setter
public class RegisterRequest {
    @NotBlank
    @Size(max = 150)
    private String fullName;

    @Email
    @NotBlank
    @Size(max = 320)
    private String email;

    @NotBlank
    @Size(min = 7, max = 30)
    private String phoneNumber;

    @NotBlank
    @Size(min = 6, max = 100)
    private String password;

    private String villaNumber;

    private UserRole role;
}

