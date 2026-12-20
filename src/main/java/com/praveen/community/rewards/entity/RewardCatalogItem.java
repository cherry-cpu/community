package com.praveen.community.rewards.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.util.UUID;
@Getter @Setter @Entity @Table(name="reward_catalog")
public class RewardCatalogItem {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(nullable=false,length=160) private String name;
 @Column(nullable=false) private int pointsCost;
 @Column(nullable=false) private boolean active;
}
