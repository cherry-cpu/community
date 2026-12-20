package com.praveen.community.bulk.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="bulk_purchases")
public class BulkPurchase {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="created_by",nullable=false,updatable=false) private UUID createdBy;
 @Column(nullable=false,length=120) private String title;
 @Column(nullable=false,length=60) private String category;
 @Column(nullable=false,precision=18,scale=3) private BigDecimal unitPrice;
 @Column(name="market_unit_price",nullable=false,precision=18,scale=3) private BigDecimal marketUnitPrice;
 @Column(name="unit_name",nullable=false,length=30) private String unitName;
 @Column(name="deadline",nullable=false) private Instant deadline;
 @Column(name="delivery_date") private Instant deliveryDate;
 @Column(name="vendor_details",length=1000) private String vendorDetails;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private BulkPurchaseStatus status;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
