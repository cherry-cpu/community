package com.praveen.community.emergency.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="sos_requests")
public class SosRequest { @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId; @Column(name="requested_by",nullable=false,updatable=false) private UUID requestedBy; @Column(nullable=false,length=1000) private String message; @Column(nullable=false) private Instant createdAt; }
