package com.praveen.community.visitor.repository;

import com.praveen.community.visitor.entity.ParcelStatusEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ParcelStatusEventRepository extends JpaRepository<ParcelStatusEvent, UUID> {
    List<ParcelStatusEvent> findByTenantIdAndParcelIdOrderByChangedAtAsc(UUID tenantId, UUID parcelId);
}
