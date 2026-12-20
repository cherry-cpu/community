package com.praveen.community.auth.controller;

import com.praveen.community.auth.dto.AdminUserRequest;
import com.praveen.community.auth.dto.AdminUserResponse;
import com.praveen.community.auth.dto.AdminUserUpdateRequest;
import com.praveen.community.auth.service.AdminUserService;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.tenant.TenantContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Community person management (create, update, disable, enable, validate) for Community Admins and Super Admins.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMMUNITY_ADMIN')")
public class AdminUserController {
    private final AdminUserService adminUserService;

    @GetMapping("/users")
    public List<AdminUserResponse> listUsers() {
        return adminUserService.listForCurrentTenant();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminUserResponse createUser(Authentication authentication,
                                        @Valid @RequestBody AdminUserRequest request) {
        return adminUserService.createForTenant(
                TenantContext.requireTenantId(), request, isSuperAdmin(authentication));
    }

    @PutMapping("/users/{id}")
    public AdminUserResponse updateUser(Authentication authentication,
                                        @PathVariable UUID id,
                                        @Valid @RequestBody AdminUserUpdateRequest request) {
        return adminUserService.updateInCurrentTenant(
                UUID.fromString(authentication.getName()), id, request, isSuperAdmin(authentication));
    }

    @PutMapping("/users/{id}/disable")
    public AdminUserResponse disableUser(Authentication authentication, @PathVariable UUID id) {
        return adminUserService.setEnabledInCurrentTenant(
                UUID.fromString(authentication.getName()), id, false, isSuperAdmin(authentication));
    }

    @PutMapping("/users/{id}/enable")
    public AdminUserResponse enableUser(Authentication authentication, @PathVariable UUID id) {
        return adminUserService.setEnabledInCurrentTenant(
                UUID.fromString(authentication.getName()), id, true, isSuperAdmin(authentication));
    }

    @PostMapping("/villas")
    @ResponseStatus(HttpStatus.CREATED)
    public Villa createVilla(@RequestParam String villaNumber) {
        return adminUserService.createVillaInCurrentTenant(villaNumber);
    }

    private boolean isSuperAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority()));
    }
}
