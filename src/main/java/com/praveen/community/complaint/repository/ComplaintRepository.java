package com.praveen.community.complaint.repository;
import com.praveen.community.complaint.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface ComplaintRepository extends JpaRepository<Complaint,UUID>{List<Complaint> findByTenantIdAndCreatedByOrderByCreatedAtDesc(UUID t, UUID u); List<Complaint> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);}
