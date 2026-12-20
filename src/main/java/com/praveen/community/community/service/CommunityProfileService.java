package com.praveen.community.community.service;

import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.dto.FamilyMemberRequest;
import com.praveen.community.community.dto.FamilyMemberResponse;
import com.praveen.community.community.dto.ProfileResponse;
import com.praveen.community.community.dto.ProfileUpdateRequest;
import com.praveen.community.community.dto.VillaResponse;
import com.praveen.community.community.entity.FamilyMember;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.community.repository.FamilyMemberRepository;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.exception.ResourceNotFoundException;
import com.praveen.community.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Tenant-scoped profile, family-member, and villa operations.
 */
@Service
@RequiredArgsConstructor
public class CommunityProfileService {
    private final UserAccountRepository userRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final VillaRepository villaRepository;

    public ProfileResponse getProfile(UUID userId) {
        return toProfile(findUser(userId));
    }

    @Transactional
    public ProfileResponse updateProfile(UUID userId, ProfileUpdateRequest request) {
        UserAccount user = findUser(userId);
        user.setFullName(request.getFullName());
        user.setPhoneNumber(request.getPhoneNumber());
        return toProfile(userRepository.save(user));
    }

    public List<FamilyMemberResponse> getFamilyMembers(UUID userId) {
        return familyMemberRepository.findByTenantIdAndResidentIdOrderByFullNameAsc(
                        TenantContext.requireTenantId(), userId)
                .stream().map(this::toFamilyMember).collect(Collectors.toList());
    }

    @Transactional
    public FamilyMemberResponse addFamilyMember(UUID userId, FamilyMemberRequest request) {
        findUser(userId);
        FamilyMember member = new FamilyMember();
        member.setTenantId(TenantContext.requireTenantId());
        member.setResidentId(userId);
        member.setFullName(request.getFullName());
        member.setRelationship(request.getRelationship());
        member.setPhoneNumber(request.getPhoneNumber());
        return toFamilyMember(familyMemberRepository.save(member));
    }

    public List<VillaResponse> getVillas() {
        return villaRepository.findByTenantIdOrderByVillaNumberAsc(TenantContext.requireTenantId())
                .stream().map(this::toVilla).collect(Collectors.toList());
    }

    private UserAccount findUser(UUID userId) {
        return userRepository.findById(userId)
                .filter(user -> TenantContext.requireTenantId().equals(user.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ProfileResponse toProfile(UserAccount user) {
        return new ProfileResponse(user.getId(), user.getEmail(), user.getFullName(),
                user.getPhoneNumber(), user.getVillaId(), user.getRole());
    }

    private FamilyMemberResponse toFamilyMember(FamilyMember member) {
        return new FamilyMemberResponse(member.getId(), member.getFullName(),
                member.getRelationship(), member.getPhoneNumber());
    }

    private VillaResponse toVilla(Villa villa) {
        return new VillaResponse(villa.getId(), villa.getVillaNumber(), villa.isActive());
    }
}
