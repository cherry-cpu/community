package com.praveen.community.complaint.repository;
import com.praveen.community.complaint.entity.ComplaintAttachment;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface ComplaintAttachmentRepository extends JpaRepository<ComplaintAttachment,UUID>{ List<ComplaintAttachment> findByTenantIdAndComplaintIdOrderByCreatedAtAsc(UUID tenantId, UUID complaintId); }
