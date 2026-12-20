package com.praveen.community.poll.repository;
import com.praveen.community.poll.entity.PollVote; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface PollVoteRepository extends JpaRepository<PollVote,UUID>{List<PollVote> findByTenantIdAndPollIdAndVoterKey(UUID tenantId,UUID pollId,String voterKey); long countByTenantIdAndPollIdAndOptionId(UUID tenantId,UUID pollId,UUID optionId);}
