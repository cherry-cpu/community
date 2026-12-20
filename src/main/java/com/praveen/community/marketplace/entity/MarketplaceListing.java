package com.praveen.community.marketplace.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="marketplace_listings")
public class MarketplaceListing {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId; @Column(name="seller_id",nullable=false,updatable=false) private UUID sellerId;
 @Column(nullable=false,length=160) private String title; @Column(nullable=false,length=4000) private String description; @Column(nullable=false,length=60) private String category;
 @Column(nullable=false,precision=18,scale=2) private BigDecimal price; @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ListingStatus status;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
