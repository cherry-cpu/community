package com.praveen.community.community.controller;

import com.praveen.community.community.dto.CommunityResponse;
import com.praveen.community.community.dto.CreateCommunityRequest;
import com.praveen.community.community.service.CommunityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
 * Community directory and management endpoints so clients can select communities by name instead of UUID.
 */
@RestController
@RequestMapping("/api/communities")
@RequiredArgsConstructor
public class CommunityController {
    private final CommunityService communityService;

    @GetMapping
    public List<CommunityResponse> listCommunities() {
        return communityService.listActive();
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<CommunityResponse> listAllCommunities() {
        return communityService.listAll();
    }

    @GetMapping("/resolve/{identifier}")
    public CommunityResponse resolveCommunity(@PathVariable String identifier) {
        return communityService.resolve(identifier);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public CommunityResponse createCommunity(@Valid @RequestBody CreateCommunityRequest request) {
        return communityService.create(request);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public CommunityResponse updateStatus(@PathVariable UUID id, @RequestParam boolean active) {
        return communityService.setActive(id, active);
    }
}

