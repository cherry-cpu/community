package com.praveen.community.communication.dto;
import lombok.AllArgsConstructor; import lombok.Getter; import java.time.Instant; import java.util.UUID;
@Getter @AllArgsConstructor public class ChatMessageResponse { private UUID id; private UUID roomId; private UUID senderId; private String content; private Instant createdAt; }
