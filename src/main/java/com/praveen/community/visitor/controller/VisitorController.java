package com.praveen.community.visitor.controller;

import com.praveen.community.visitor.dto.ParcelRequest;
import com.praveen.community.visitor.dto.ParcelResponse;
import com.praveen.community.visitor.dto.VisitorRequest;
import com.praveen.community.visitor.dto.VisitorResponse;
import com.praveen.community.visitor.dto.WatchmanVisitorRequest;
import com.praveen.community.visitor.service.VisitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/visitors")
@RequiredArgsConstructor
@PreAuthorize("!hasRole('VENDOR')")
public class VisitorController {
    private final VisitorService service;

    @PostMapping
    public VisitorResponse create(Authentication a, @Valid @RequestBody VisitorRequest r) {
        return service.create(id(a), r);
    }

    @GetMapping
    public List<VisitorResponse> list(Authentication a,
                                      @RequestParam(required = false) String villaNumber) {
        return service.list(id(a), isStaffOrSecurity(a), villaNumber);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("!hasRole('SECURITY')")
    public VisitorResponse approve(Authentication a, @PathVariable UUID id) {
        return service.approve(id(a), id);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("!hasRole('SECURITY')")
    public VisitorResponse reject(Authentication a, @PathVariable UUID id) {
        return service.reject(id(a), id);
    }

    @PutMapping("/{id}/revoke")
    public VisitorResponse revoke(Authentication a, @PathVariable UUID id) {
        return service.revoke(id(a), id, isAdmin(a));
    }

    @PostMapping("/watchman-request")
    @PreAuthorize("hasAnyRole('SECURITY','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public VisitorResponse watchmanRequest(Authentication a, @Valid @RequestBody WatchmanVisitorRequest r) {
        return service.watchmanRequest(id(a), r);
    }

    @PutMapping("/{id}/clear")
    @PreAuthorize("hasAnyRole('SECURITY','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public VisitorResponse clear(Authentication a, @PathVariable UUID id) {
        return service.clear(id(a), id);
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('SECURITY','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public VisitorResponse scan(Authentication a, @RequestParam String token) {
        return service.scan(id(a), token);
    }

    @PostMapping("/parcels")
    public ParcelResponse parcel(Authentication a, @Valid @RequestBody ParcelRequest r) {
        return service.createParcel(id(a), r, isStaffOrSecurity(a));
    }

    @GetMapping("/parcels")
    public List<ParcelResponse> parcels(Authentication a,
                                        @RequestParam(required = false) String villaNumber) {
        return service.listParcels(id(a), isStaffOrSecurity(a), villaNumber);
    }

    @PutMapping("/parcels/{id}/collect")
    public ParcelResponse collect(Authentication a, @PathVariable UUID id) {
        return service.collectParcel(id(a), id, isStaffOrSecurity(a));
    }

    @PutMapping("/parcels/{id}/ready")
    @PreAuthorize("hasAnyRole('SECURITY','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public ParcelResponse ready(Authentication a, @PathVariable UUID id) {
        return service.markReady(id(a), id);
    }

    @GetMapping("/houses")
    @PreAuthorize("hasAnyRole('SECURITY','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public List<Map<String, Object>> houses() {
        return service.listHouseResidents();
    }

    private boolean isAdmin(Authentication a) {
        return a.getAuthorities().stream().anyMatch(auth -> {
            String role = auth.getAuthority();
            return "ROLE_COMMUNITY_ADMIN".equals(role)
                    || "ROLE_SUPER_ADMIN".equals(role);
        });
    }

    private boolean isStaffOrSecurity(Authentication a) {
        return a.getAuthorities().stream().anyMatch(auth -> {
            String role = auth.getAuthority();
            return "ROLE_SECURITY".equals(role)
                    || "ROLE_COMMUNITY_ADMIN".equals(role)
                    || "ROLE_SUPER_ADMIN".equals(role);
        });
    }

    private UUID id(Authentication a) {
        return UUID.fromString(a.getName());
    }
}
