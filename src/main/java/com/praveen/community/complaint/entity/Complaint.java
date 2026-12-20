package com.praveen.community.complaint.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="complaints") public class Complaint {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="ticket_number",nullable=false,unique=true,length=40) private String ticketNumber;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="created_by",nullable=false,updatable=false) private UUID createdBy;
 @Column(name="assigned_to") private UUID assignedTo;
 @Column(nullable=false,length=60) private String category;
 @Column(nullable=false,length=4000) private String description;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ComplaintStatus status;
 @Column(name="sla_due_at",nullable=false) private Instant slaDueAt;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
}
