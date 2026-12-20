package com.praveen.community.complaint.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="complaint_attachments")
public class ComplaintAttachment {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="complaint_id",nullable=false,updatable=false) private UUID complaintId;
 @Column(name="uploaded_by",nullable=false,updatable=false) private UUID uploadedBy;
 @Column(name="file_name",nullable=false,length=255) private String fileName;
 @Column(name="content_type",nullable=false,length=100) private String contentType;
 @Column(name="file_size",nullable=false) private long fileSize;
 @Column(name="storage_key",nullable=false,length=500) private String storageKey;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
