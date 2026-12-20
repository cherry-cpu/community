package com.praveen.community.communication.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="chat_rooms")
public class ChatRoom {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ChatType type; @Column(name="created_by",nullable=false) private UUID createdBy; @Column(nullable=false,length=160) private String name; @Column(nullable=false) private Instant createdAt;
}
