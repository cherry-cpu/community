package com.praveen.community.marketplace.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="marketplace_wishlist",uniqueConstraints=@UniqueConstraint(name="uk_wishlist",columnNames={"listing_id","user_id"}))
public class MarketplaceWishlist {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId; @Column(name="listing_id",nullable=false,updatable=false) private UUID listingId; @Column(name="user_id",nullable=false,updatable=false) private UUID userId; @Column(nullable=false) private Instant createdAt;
}
