package com.praveen.community.community.repository;

import com.praveen.community.community.entity.FamilyMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Tenant and resident scoped family-member data access.
 */
public interface FamilyMemberRepository extends JpaRepository<FamilyMember, UUID> {
    List<FamilyMember> findByTenantIdAndResidentIdOrderByFullNameAsc(UUID tenantId, UUID residentId);
}
