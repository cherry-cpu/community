package com.praveen.community.communication.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.util.UUID;
@Getter @Setter @Entity @Table(name="chat_members",uniqueConstraints=@UniqueConstraint(name="uk_chat_member",columnNames={"room_id","user_id"}))
public class ChatMember { @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId; @Column(name="room_id",nullable=false,updatable=false) private UUID roomId; @Column(name="user_id",nullable=false,updatable=false) private UUID userId; }
