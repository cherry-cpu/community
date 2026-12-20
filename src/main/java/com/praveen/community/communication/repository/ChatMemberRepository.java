package com.praveen.community.communication.repository;
import com.praveen.community.communication.entity.ChatMember; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional; import java.util.UUID;
public interface ChatMemberRepository extends JpaRepository<ChatMember,UUID>{Optional<ChatMember> findByTenantIdAndRoomIdAndUserId(UUID t,UUID r,UUID u);}
