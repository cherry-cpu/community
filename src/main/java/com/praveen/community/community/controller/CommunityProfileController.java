package com.praveen.community.community.controller;

import com.praveen.community.community.dto.FamilyMemberRequest;
import com.praveen.community.community.dto.FamilyMemberResponse;
import com.praveen.community.community.dto.ProfileResponse;
import com.praveen.community.community.dto.ProfileUpdateRequest;
import com.praveen.community.community.dto.VillaResponse;
import com.praveen.community.community.service.CommunityProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

/**
 * Resident profile, family-member, and villa endpoints.
 */
@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
public class CommunityProfileController {
    private final CommunityProfileService profileService;

    @GetMapping("/profile")
    public ProfileResponse getProfile(Authentication authentication) {
        return profileService.getProfile(currentUserId(authentication));
    }

    @PutMapping("/profile")
    public ProfileResponse updateProfile(Authentication authentication,
                                         @Valid @RequestBody ProfileUpdateRequest request) {
        return profileService.updateProfile(currentUserId(authentication), request);
    }

    @GetMapping("/profile/family-members")
    public List<FamilyMemberResponse> getFamilyMembers(Authentication authentication) {
        return profileService.getFamilyMembers(currentUserId(authentication));
    }

    @PostMapping("/profile/family-members")
    public FamilyMemberResponse addFamilyMember(Authentication authentication,
                                                @Valid @RequestBody FamilyMemberRequest request) {
        return profileService.addFamilyMember(currentUserId(authentication), request);
    }

    @GetMapping("/villas")
    public List<VillaResponse> getVillas() {
        return profileService.getVillas();
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
