package com.praveen.community.marketplace.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="vendor_profiles")
public class VendorProfile {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId; @Column(name="owner_id",nullable=false,updatable=false) private UUID ownerId;
 @Column(nullable=false,length=160) private String name; @Column(nullable=false,length=60) private String category; @Column(nullable=false,length=500) private String contact;
 @Column(nullable=false) private boolean approved; @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
