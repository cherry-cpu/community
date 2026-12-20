package com.praveen.community.poll.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="poll_votes",uniqueConstraints=@UniqueConstraint(name="uk_poll_voter_option",columnNames={"poll_id","voter_key","option_id"}))
public class PollVote {
 @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId;
 @Column(name="poll_id",nullable=false,updatable=false) private UUID pollId; @Column(name="option_id",nullable=false,updatable=false) private UUID optionId;
 @Column(name="voter_key",nullable=false,updatable=false,length=64) private String voterKey; @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
}
