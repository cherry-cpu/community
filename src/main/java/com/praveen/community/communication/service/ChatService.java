package com.praveen.community.communication.service;
import com.praveen.community.communication.dto.*; import com.praveen.community.communication.entity.*; import com.praveen.community.communication.repository.*;
import com.praveen.community.communication.dto.ChatMessageRequest;
import com.praveen.community.communication.dto.ChatMessageResponse;
import com.praveen.community.communication.entity.ChatMember;
import com.praveen.community.communication.entity.ChatMessage;
import com.praveen.community.communication.entity.ChatRoom;
import com.praveen.community.communication.entity.ChatType;
import com.praveen.community.exception.ResourceNotFoundException; import com.praveen.community.tenant.TenantContext;
import com.praveen.community.communication.repository.ChatMemberRepository;
import com.praveen.community.communication.repository.ChatMessageRepository;
import com.praveen.community.communication.repository.ChatRoomRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.Instant; import java.util.*; import java.util.stream.Collectors;
@Service @RequiredArgsConstructor public class ChatService {
 private final ChatRoomRepository rooms; private final ChatMemberRepository members; private final ChatMessageRepository messages;
 @Transactional public ChatRoom createCommunityRoom(UUID user, String name){ChatRoom r=new ChatRoom();r.setTenantId(TenantContext.requireTenantId());r.setType(ChatType.COMMUNITY);r.setCreatedBy(user);r.setName(name);r.setCreatedAt(Instant.now());r=rooms.save(r);addMember(r.getId(),user);return r;}
 @Transactional public ChatMessageResponse send(UUID user, UUID roomId, ChatMessageRequest request){requireMember(roomId,user);
     ChatMessage m=new ChatMessage();m.setTenantId(TenantContext.requireTenantId());m.setRoomId(roomId);m.setSenderId(user);m.setContent(request.getContent());m.setCreatedAt(Instant.now());return out(messages.save(m));}
 public List<ChatMessageResponse> history(UUID user,UUID roomId){requireMember(roomId,user);return messages.findByTenantIdAndRoomIdOrderByCreatedAtAsc(TenantContext.requireTenantId(),roomId).stream().map(this::out).collect(Collectors.toList());}
 @Transactional public void addMember(UUID roomId,UUID user){ChatRoom r=rooms.findById(roomId).filter(x->TenantContext.requireTenantId().equals(x.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Chat room not found"));if(members.findByTenantIdAndRoomIdAndUserId(r.getTenantId(),roomId,user).isPresent())return;
     ChatMember m=new ChatMember();m.setTenantId(r.getTenantId());m.setRoomId(roomId);m.setUserId(user);members.save(m);}
 private void requireMember(UUID roomId,UUID user){rooms.findById(roomId).filter(x->TenantContext.requireTenantId().equals(x.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Chat room not found"));members.findByTenantIdAndRoomIdAndUserId(TenantContext.requireTenantId(),roomId,user).orElseThrow(()->new ResourceNotFoundException("Chat membership not found"));}
 private ChatMessageResponse out(ChatMessage m){return new ChatMessageResponse(m.getId(),m.getRoomId(),m.getSenderId(),m.getContent(),m.getCreatedAt());}
}
