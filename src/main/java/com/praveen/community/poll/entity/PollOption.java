package com.praveen.community.poll.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.util.UUID;
@Getter @Setter @Entity @Table(name="poll_options")
public class PollOption {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId; @Column(name="poll_id",nullable=false,updatable=false) private UUID pollId;
 @Column(nullable=false,length=200) private String label; @Column(name="display_order",nullable=false) private int displayOrder;
}
