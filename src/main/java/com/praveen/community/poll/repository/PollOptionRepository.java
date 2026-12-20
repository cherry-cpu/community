package com.praveen.community.poll.repository;
import com.praveen.community.poll.entity.PollOption; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface PollOptionRepository extends JpaRepository<PollOption,UUID>{List<PollOption> findByTenantIdAndPollIdOrderByDisplayOrderAsc(UUID tenantId,UUID pollId);}
