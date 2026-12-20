package com.praveen.community.emergency.controller;

import com.praveen.community.emergency.dto.SosRequestDto;
import com.praveen.community.emergency.entity.SosRequest;
import com.praveen.community.emergency.service.SosService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/emergency")
@RequiredArgsConstructor
public class SosController {
    private final SosService service;

    @PostMapping("/sos")
    public SosRequest activate(Authentication a, @Valid @RequestBody SosRequestDto r) {
        return service.activate(UUID.fromString(a.getName()), r);
    }

    @GetMapping("/sos")
    @PreAuthorize("hasAnyRole('SECURITY','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public List<Map<String, Object>> list() {
        return service.listCommunitySos();
    }
}
