package com.praveen.community.event.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="event_images")
public class EventImage {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="event_id",nullable=false,updatable=false) private UUID eventId;
 @Column(name="file_name",nullable=false,length=255) private String fileName;
 @Column(name="content_type",nullable=false,length=100) private String contentType;
 @Column(name="file_size",nullable=false) private long fileSize;
 @Column(name="storage_key",nullable=false,length=500) private String storageKey;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
