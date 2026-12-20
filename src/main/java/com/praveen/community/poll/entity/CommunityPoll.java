package com.praveen.community.poll.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="community_polls")
public class CommunityPoll {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id;
 @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="created_by",nullable=false,updatable=false) private UUID createdBy;
 @Column(nullable=false,length=200) private String question;
 @Column(name="anonymous_voting",nullable=false) private boolean anonymousVoting;
 @Column(name="multiple_choice",nullable=false) private boolean multipleChoice;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private PollStatus status;
 @Column(name="closes_at") private Instant closesAt;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
