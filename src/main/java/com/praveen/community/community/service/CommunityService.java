package com.praveen.community.community.service;

import com.praveen.community.community.dto.CommunityResponse;
import com.praveen.community.community.dto.CreateCommunityRequest;
import com.praveen.community.community.entity.Community;
import com.praveen.community.community.repository.CommunityRepository;
import com.praveen.community.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Manages community (tenant) records and resolves human-readable community names/codes to tenant UUIDs.
 */
@Service
@RequiredArgsConstructor
public class CommunityService {
    private final CommunityRepository communityRepository;

    public List<CommunityResponse> listActive() {
        return communityRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CommunityResponse> listAll() {
        return communityRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CommunityResponse setActive(UUID id, boolean active) {
        Community community = communityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Community not found"));
        community.setActive(active);
        return toResponse(communityRepository.save(community));
    }

    public CommunityResponse resolve(String identifier) {
        UUID tenantId = resolveTenantId(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("Community not found: " + identifier));
        Community community = communityRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Community not found: " + identifier));
        return toResponse(community);
    }

    public Optional<UUID> resolveTenantId(String rawIdentifier) {
        if (rawIdentifier == null || rawIdentifier.trim().isEmpty()) {
            return Optional.empty();
        }
        String trimmed = rawIdentifier.trim();
        try {
            return Optional.of(UUID.fromString(trimmed));
        } catch (IllegalArgumentException ignored) {
            // Fall back to short code or display name lookup.
        }
        return communityRepository.findByCodeIgnoreCaseAndActiveTrue(trimmed)
                .or(() -> communityRepository.findByNameIgnoreCaseAndActiveTrue(trimmed))
                .map(Community::getId);
    }

    @Transactional
    public CommunityResponse create(CreateCommunityRequest request) {
        String name = request.getName().trim();
        String code = normalizeCode(request.getCode(), name);
        if (communityRepository.existsByNameIgnoreCaseOrCodeIgnoreCase(name, code)) {
            throw new IllegalArgumentException("Community name or code already exists");
        }
        Community community = new Community();
        community.setName(name);
        community.setCode(code);
        community.setCity(trimToNull(request.getCity()));
        community.setAddress(trimToNull(request.getAddress()));
        community.setActive(true);
        return toResponse(communityRepository.save(community));
    }

    private String normalizeCode(String rawCode, String name) {
        String source = (rawCode == null || rawCode.trim().isEmpty()) ? name : rawCode;
        String slug = source.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (slug.isEmpty()) {
            throw new IllegalArgumentException("Community code must contain alphanumeric characters");
        }
        return slug;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private CommunityResponse toResponse(Community community) {
        return new CommunityResponse(
                community.getId(),
                community.getName(),
                community.getCode(),
                community.getCity(),
                community.getAddress(),
                community.isActive());
    }
}

