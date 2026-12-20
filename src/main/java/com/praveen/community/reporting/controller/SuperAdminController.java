package com.praveen.community.reporting.controller;

import com.praveen.community.auth.dto.AdminUserRequest;
import com.praveen.community.auth.dto.AdminUserResponse;
import com.praveen.community.reporting.service.SuperAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/**
 * Super Admin cross-community overview, filtering, and account provisioning endpoints.
 */
@RestController
@RequestMapping("/api/super-admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminController {
    private final SuperAdminService superAdminService;

    @GetMapping("/overview")
    public Map<String, Object> overview(@RequestParam(required = false) UUID communityId) {
        return superAdminService.overview(communityId);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminUserResponse createUser(@Valid @RequestBody AdminUserRequest request) {
        return superAdminService.createAccount(request);
    }
}
