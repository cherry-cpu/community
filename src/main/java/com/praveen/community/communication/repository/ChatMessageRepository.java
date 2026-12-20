package com.praveen.community.communication.repository;
import com.praveen.community.communication.entity.ChatMessage; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface ChatMessageRepository extends JpaRepository<ChatMessage,UUID>{List<ChatMessage> findByTenantIdAndRoomIdOrderByCreatedAtAsc(UUID t,UUID r);}
