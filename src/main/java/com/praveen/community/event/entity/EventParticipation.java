package com.praveen.community.event.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="event_participations",uniqueConstraints=@UniqueConstraint(name="uk_event_participant",columnNames={"event_id","resident_id","type"}))
public class EventParticipation {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false) private UUID tenantId;
 @Column(name="event_id",nullable=false) private UUID eventId; @Column(name="resident_id",nullable=false) private UUID residentId;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private EventParticipationType type; @Column(nullable=false) private Instant createdAt;
}
