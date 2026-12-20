package com.praveen.community.event.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="event_expenses")
public class EventExpense {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false) private UUID tenantId;
 @Column(name="event_id",nullable=false) private UUID eventId; @Column(nullable=false,length=200) private String description;
 @Column(nullable=false,precision=18,scale=2) private BigDecimal amount; @Column(name="recorded_by",nullable=false) private UUID recordedBy; @Column(nullable=false) private Instant createdAt;
}
