package com.praveen.community.bulk.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="bulk_purchase_participations",uniqueConstraints=@UniqueConstraint(name="uk_bulk_participant",columnNames={"purchase_id","resident_id"}))
public class BulkPurchaseParticipation {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="purchase_id",nullable=false,updatable=false) private UUID purchaseId;
 @Column(name="resident_id",nullable=false,updatable=false) private UUID residentId;
 @Column(nullable=false,precision=18,scale=3) private BigDecimal quantity;
 @Column(nullable=false,precision=18,scale=2) private BigDecimal amount;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
