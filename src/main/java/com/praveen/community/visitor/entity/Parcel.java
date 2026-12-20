package com.praveen.community.visitor.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="parcels") public class Parcel {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="resident_id",nullable=false,updatable=false) private UUID residentId;
 @Column(name="courier_name",nullable=false,length=100) private String courierName;
 @Column(name="tracking_reference",length=150) private String trackingReference;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private ParcelStatus status;
 @Column(name="received_at",nullable=false) private Instant receivedAt;
 @Column(name="collected_at") private Instant collectedAt;
}
