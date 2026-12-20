package com.praveen.community.visitor.repository;

import com.praveen.community.visitor.entity.Parcel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ParcelRepository extends JpaRepository<Parcel, UUID> {
    List<Parcel> findByTenantIdAndResidentIdOrderByReceivedAtDesc(UUID tenantId, UUID residentId);

    List<Parcel> findByTenantIdOrderByReceivedAtDesc(UUID tenantId);
}
