package com.praveen.community.event.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="community_events")
public class CommunityEvent {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="created_by",nullable=false,updatable=false) private UUID createdBy;
 @Column(nullable=false,length=160) private String title; @Column(nullable=false,length=4000) private String description;
 @Column(nullable=false) private Instant startsAt; @Column(nullable=false) private Instant endsAt;
 @Column(nullable=false,precision=18,scale=2) private BigDecimal budget;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private EventStatus status;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
