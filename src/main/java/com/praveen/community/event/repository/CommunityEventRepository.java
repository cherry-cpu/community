package com.praveen.community.event.repository;
import com.praveen.community.event.entity.CommunityEvent; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface CommunityEventRepository extends JpaRepository<CommunityEvent,UUID>{List<CommunityEvent> findByTenantIdOrderByStartsAtAsc(UUID tenantId);}
