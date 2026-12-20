package com.praveen.community.communication.repository;
import com.praveen.community.communication.entity.ChatRoom; import org.springframework.data.jpa.repository.JpaRepository; import java.util.UUID;
public interface ChatRoomRepository extends JpaRepository<ChatRoom,UUID>{}
