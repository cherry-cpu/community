package com.praveen.community.directory.controller;

import com.praveen.community.directory.dto.ServiceProviderRequest;
import com.praveen.community.directory.entity.ServiceProvider;
import com.praveen.community.directory.service.ServiceDirectoryService;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/service-directory")
@RequiredArgsConstructor
public class ServiceDirectoryController {
    private final ServiceDirectoryService service;

    @PostMapping
    public ServiceProvider submit(Authentication a, @Valid @RequestBody ServiceProviderRequest r) {
        return service.submit(id(a), r);
    }

    @GetMapping
    public List<ServiceProvider> search(@RequestParam(required = false) String category) {
        return service.search(category);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('VENDOR','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public List<ServiceProvider> mine(Authentication a) {
        return service.myServices(id(a));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    public List<ServiceProvider> pending() {
        return service.pendingServices();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('VENDOR','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public ServiceProvider update(Authentication a, @PathVariable UUID id, @Valid @RequestBody ServiceProviderRequest r) {
        boolean isAdmin = a.getAuthorities().stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_SUPER_ADMIN") || x.getAuthority().equals("ROLE_COMMUNITY_ADMIN"));
        return service.update(id(a), id, r, isAdmin);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    public ServiceProvider approve(@PathVariable UUID id) {
        return service.approve(id);
    }

    private UUID id(Authentication a) {
        return UUID.fromString(a.getName());
    }
}
