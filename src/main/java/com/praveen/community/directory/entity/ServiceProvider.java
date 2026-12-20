package com.praveen.community.directory.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="service_providers")
public class ServiceProvider {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="owner_id",nullable=false,updatable=false) private UUID ownerId;
 @Column(nullable=false,length=160) private String name;
 @Column(nullable=false,length=80) private String category;
 @Column(nullable=false,length=500) private String contact;
 @Column(nullable=false,precision=3,scale=2) private BigDecimal rating=BigDecimal.ZERO;
 @Column(nullable=false) private boolean approved;
 @Column(nullable=false) private Instant createdAt;
}
