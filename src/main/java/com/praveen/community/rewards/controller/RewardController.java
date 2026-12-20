package com.praveen.community.rewards.controller;
import com.praveen.community.rewards.dto.*; import com.praveen.community.rewards.entity.*;
import com.praveen.community.rewards.dto.RewardAwardRequest;
import com.praveen.community.rewards.dto.RewardBalanceResponse;
import com.praveen.community.rewards.dto.RewardRedeemRequest;
import com.praveen.community.rewards.entity.RewardCatalogItem;
import com.praveen.community.rewards.entity.RewardPointLedger;
import com.praveen.community.rewards.service.RewardService; import lombok.RequiredArgsConstructor; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid; import java.util.*;
@RestController @RequestMapping("/api/rewards") @RequiredArgsConstructor @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public class RewardController {
 private final RewardService service;
 @GetMapping("/balance") public RewardBalanceResponse balance(Authentication a){return service.balance(id(a));}
 @GetMapping("/catalog") public List<RewardCatalogItem> catalog(){return service.catalog();}
 @PostMapping("/redeem") public RewardPointLedger redeem(Authentication a, @Valid @RequestBody RewardRedeemRequest r){return service.redeem(id(a),r);}
 @PostMapping("/award") @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public RewardPointLedger award(@Valid @RequestBody RewardAwardRequest r){return service.award(r);}
 private UUID id(Authentication a){return UUID.fromString(a.getName());}
}
