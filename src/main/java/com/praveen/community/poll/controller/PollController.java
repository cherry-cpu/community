package com.praveen.community.poll.controller;
import com.praveen.community.poll.dto.*;
import com.praveen.community.poll.dto.PollRequest;
import com.praveen.community.poll.dto.PollResponse;
import com.praveen.community.poll.dto.VoteRequest;
import com.praveen.community.poll.service.PollService; import lombok.RequiredArgsConstructor; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid; import java.util.*; import java.util.List;
@RestController @RequestMapping("/api/polls") @RequiredArgsConstructor @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public class PollController {
 private final PollService service;

    @PostMapping public PollResponse create(Authentication a, @Valid @RequestBody PollRequest r){return service.create(id(a),r);}
 @GetMapping public List<PollResponse> list(){return service.list();}
 @PostMapping("/{id}/votes") public PollResponse vote(Authentication a,@PathVariable UUID id,@Valid @RequestBody VoteRequest r){return service.vote(id(a),id,r);}
 @PutMapping("/{id}/close") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public PollResponse close(@PathVariable UUID id){return service.close(id);}
 private UUID id(Authentication a){return UUID.fromString(a.getName());}
}
