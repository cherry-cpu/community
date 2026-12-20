package com.praveen.community.rewards.service;
import com.praveen.community.rewards.dto.*; import com.praveen.community.rewards.entity.*; import com.praveen.community.rewards.repository.*; import com.praveen.community.exception.ResourceNotFoundException;
import com.praveen.community.rewards.dto.RewardAwardRequest;
import com.praveen.community.rewards.dto.RewardBalanceResponse;
import com.praveen.community.rewards.dto.RewardRedeemRequest;
import com.praveen.community.rewards.entity.RewardCatalogItem;
import com.praveen.community.rewards.entity.RewardEntryType;
import com.praveen.community.rewards.entity.RewardPointLedger;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.rewards.repository.RewardCatalogRepository;
import com.praveen.community.rewards.repository.RewardPointLedgerRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.Instant; import java.util.*;
@Service @RequiredArgsConstructor public class RewardService {
 private final RewardPointLedgerRepository ledger; private final RewardCatalogRepository catalog;
 @Transactional public RewardPointLedger award(RewardAwardRequest r){UUID tenant=TenantContext.requireTenantId();if(ledger.findByTenantIdAndUserIdAndSourceKey(tenant,r.getUserId(),r.getSourceType()+":"+r.getSourceKey()).isPresent())throw new IllegalArgumentException("Reward already awarded for this source");RewardPointLedger e=new RewardPointLedger();e.setTenantId(tenant);e.setUserId(r.getUserId());e.setType(RewardEntryType.EARN);e.setPoints(r.getPoints());e.setSourceType(r.getSourceType());e.setSourceKey(r.getSourceType()+":"+r.getSourceKey());e.setIdempotencyKey("earn:"+e.getSourceKey());e.setDescription(r.getDescription());e.setCreatedAt(Instant.now());return ledger.save(e);}
 public RewardBalanceResponse balance(UUID user){int balance=ledger.findByTenantIdAndUserId(TenantContext.requireTenantId(),user).stream().mapToInt(e->e.getType()==RewardEntryType.EARN?e.getPoints():-e.getPoints()).sum();return new RewardBalanceResponse(user,balance);}
 public List<RewardCatalogItem> catalog(){return catalog.findByTenantIdAndActiveTrue(TenantContext.requireTenantId());}
 @Transactional public RewardPointLedger redeem(UUID user, RewardRedeemRequest r){UUID tenant=TenantContext.requireTenantId();Optional<RewardPointLedger> replay=ledger.findByTenantIdAndUserIdAndIdempotencyKey(tenant,user,"redeem:"+r.getIdempotencyKey());if(replay.isPresent())return replay.get();RewardCatalogItem item=catalog.findById(r.getCatalogItemId()).filter(x->tenant.equals(x.getTenantId())&&x.isActive()).orElseThrow(()->new ResourceNotFoundException("Reward item not found"));if(balance(user).getBalance()<item.getPointsCost())throw new IllegalArgumentException("Insufficient reward points");RewardPointLedger e=new RewardPointLedger();e.setTenantId(tenant);e.setUserId(user);e.setType(RewardEntryType.REDEEM);e.setPoints(item.getPointsCost());e.setSourceType("CATALOG_REDEMPTION");e.setSourceKey("redemption:"+r.getIdempotencyKey());e.setIdempotencyKey("redeem:"+r.getIdempotencyKey());e.setDescription(item.getName());e.setCreatedAt(Instant.now());return ledger.save(e);}
}
