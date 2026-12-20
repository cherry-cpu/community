package com.praveen.community.communication.controller;
import com.praveen.community.communication.dto.*;
import com.praveen.community.communication.dto.ChatMessageRequest;
import com.praveen.community.communication.dto.ChatMessageResponse;
import com.praveen.community.communication.service.ChatService; import lombok.RequiredArgsConstructor; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid; import java.util.*; import java.util.List;
@RestController @RequestMapping("/api/chat") @RequiredArgsConstructor public class ChatController {
 private final ChatService service;
 @PostMapping("/rooms") public Object create(@RequestParam String name,Authentication a){return service.createCommunityRoom(id(a),name);}
 @PostMapping("/rooms/{roomId}/messages") public ChatMessageResponse send(Authentication a, @PathVariable UUID roomId, @Valid @RequestBody ChatMessageRequest r){return service.send(id(a),roomId,r);}
 @GetMapping("/rooms/{roomId}/messages") public List<ChatMessageResponse> history(Authentication a,@PathVariable UUID roomId){return service.history(id(a),roomId);}
 @PostMapping("/rooms/{roomId}/members/{userId}") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public void addMember(@PathVariable UUID roomId,@PathVariable UUID userId){service.addMember(roomId,userId);}
 private UUID id(Authentication a){return UUID.fromString(a.getName());}
}
