package com.praveen.community.complaint.controller;
import com.praveen.community.complaint.dto.*;
import com.praveen.community.complaint.dto.ComplaintAttachmentRequest;
import com.praveen.community.complaint.dto.ComplaintRequest;
import com.praveen.community.complaint.dto.ComplaintResponse;
import com.praveen.community.complaint.dto.ComplaintUpdateRequest;
import com.praveen.community.complaint.service.ComplaintService; import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid; import java.util.*;
@RestController @RequestMapping("/api/complaints") @RequiredArgsConstructor @PreAuthorize("!hasRole('VENDOR')") public class ComplaintController {
 private final ComplaintService service;

    @PostMapping public ComplaintResponse create(Authentication a, @Valid @RequestBody ComplaintRequest r){return service.create(id(a),r);}
 @GetMapping public List<ComplaintResponse> list(Authentication a){
  boolean staff=a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_SECURITY")||x.getAuthority().equals("ROLE_COMMUNITY_ADMIN")||x.getAuthority().equals("ROLE_SUPER_ADMIN"));
  return staff?service.adminList():service.list(id(a));
 }
 @GetMapping("/admin") @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','SECURITY')") public List<ComplaintResponse> adminList(){return service.adminList();}
 @PutMapping("/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','SECURITY')") public ComplaintResponse update(Authentication a, @PathVariable UUID id, @Valid @RequestBody ComplaintUpdateRequest r){return service.update(id(a),id,r);}
 @PostMapping("/{id}/attachments") public void attachment(Authentication a,@PathVariable UUID id,@Valid @RequestBody ComplaintAttachmentRequest r){service.addAttachment(id(a),id,r);}
 private UUID id(Authentication a){return UUID.fromString(a.getName());}
}
