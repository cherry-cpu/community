package com.praveen.community.bulk.controller;
import com.praveen.community.bulk.dto.*;
import com.praveen.community.bulk.dto.BulkPurchaseRequest;
import com.praveen.community.bulk.dto.BulkPurchaseResponse;
import com.praveen.community.bulk.dto.ParticipationRequest;
import com.praveen.community.bulk.service.BulkPurchaseService; import lombok.RequiredArgsConstructor; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid; import java.util.*; import java.util.List;
@RestController @RequestMapping("/api/bulk-purchases") @RequiredArgsConstructor @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public class BulkPurchaseController {
 private final BulkPurchaseService service;
 @PostMapping public BulkPurchaseResponse create(Authentication a, @Valid @RequestBody BulkPurchaseRequest r){return service.create(id(a),r);}
 @GetMapping public List<BulkPurchaseResponse> list(){return service.list();}
 @PutMapping("/{id}/participation") public BulkPurchaseResponse participate(Authentication a,@PathVariable UUID id,@Valid @RequestBody ParticipationRequest r){return service.participate(id(a),id,r);}
 @PutMapping("/{id}/close") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public BulkPurchaseResponse close(@PathVariable UUID id){return service.close(id);}
 private UUID id(Authentication a){return UUID.fromString(a.getName());}
}
