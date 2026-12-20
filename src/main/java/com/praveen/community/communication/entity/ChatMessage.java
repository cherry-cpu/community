package com.praveen.community.communication.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="chat_messages")
public class ChatMessage { @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId; @Column(name="room_id",nullable=false,updatable=false) private UUID roomId; @Column(name="sender_id",nullable=false,updatable=false) private UUID senderId; @Column(nullable=false,length=2000) private String content; @Column(nullable=false) private Instant createdAt; }
