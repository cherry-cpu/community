package com.praveen.community.event.controller;
import com.praveen.community.event.dto.*;
import com.praveen.community.event.dto.*;
import com.praveen.community.event.entity.EventParticipationType;
import com.praveen.community.event.entity.EventStatus;
import com.praveen.community.event.service.EventService; import lombok.RequiredArgsConstructor; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid; import java.util.*;
@RestController @RequestMapping("/api/events") @RequiredArgsConstructor @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public class EventController {
 private final EventService service;
 @PostMapping public EventResponse create(Authentication a, @Valid @RequestBody EventRequest r){return service.create(id(a),r);}
 @GetMapping public List<EventResponse> list(){return service.list();}
 @GetMapping("/{id}/participants") public List<EventResponse.ParticipantDetail> participants(@PathVariable UUID id){return service.participants(id);}
 @PostMapping("/{id}/contributions") public EventResponse contribute(Authentication a,@PathVariable UUID id,@Valid @RequestBody EventContributionRequest r){return service.contribute(id(a),id,r);}
 @PostMapping("/{id}/expenses") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public EventResponse expense(Authentication a,@PathVariable UUID id,@Valid @RequestBody EventExpenseRequest r){return service.expense(id(a),id,r);}
 @PutMapping("/{id}/attendance") public EventResponse attendance(Authentication a,@PathVariable UUID id){return service.participate(id(a),id,EventParticipationType.ATTENDANCE);}
 @PutMapping("/{id}/volunteer") public EventResponse volunteer(Authentication a,@PathVariable UUID id){return service.participate(id(a),id,EventParticipationType.VOLUNTEER);}
 @PutMapping("/{id}/status") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public EventResponse status(@PathVariable UUID id,@RequestParam EventStatus value){return service.changeStatus(id,value);}
 @PostMapping("/{id}/images") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public void image(@PathVariable UUID id,@Valid @RequestBody EventImageRequest r){service.addImage(id,r);}
 @PostMapping("/{id}/settle") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public EventSettlementResponse settle(Authentication a, @PathVariable UUID id) { return service.settle(id(a), id); }
 private UUID id(Authentication a){return UUID.fromString(a.getName());}
}
