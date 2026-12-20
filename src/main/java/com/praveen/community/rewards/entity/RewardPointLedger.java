package com.praveen.community.rewards.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="reward_point_ledger", uniqueConstraints={
 @UniqueConstraint(name="uk_reward_source", columnNames={"tenant_id","user_id","source_key"}),
 @UniqueConstraint(name="uk_reward_idempotency", columnNames={"tenant_id","user_id","idempotency_key"})
})
public class RewardPointLedger {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="user_id",nullable=false,updatable=false) private UUID userId;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=10) private RewardEntryType type;
 @Column(nullable=false) private int points;
 @Column(name="source_type",nullable=false,length=60) private String sourceType;
 @Column(name="source_key",nullable=false,length=160) private String sourceKey;
 @Column(name="idempotency_key",nullable=false,length=160) private String idempotencyKey;
 @Column(nullable=false,length=200) private String description;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
