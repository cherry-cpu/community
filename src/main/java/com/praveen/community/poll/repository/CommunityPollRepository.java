package com.praveen.community.poll.repository;
import com.praveen.community.poll.entity.*;
import com.praveen.community.poll.entity.CommunityPoll;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface CommunityPollRepository extends JpaRepository<CommunityPoll,UUID>{List<CommunityPoll> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);}
