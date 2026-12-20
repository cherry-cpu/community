package com.praveen.community.rewards.service;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.rewards.dto.RewardAwardRequest;
import com.praveen.community.rewards.dto.RewardRedeemRequest;
import com.praveen.community.rewards.entity.RewardCatalogItem;
import com.praveen.community.rewards.entity.RewardPointLedger;
import com.praveen.community.rewards.repository.RewardCatalogRepository;
import com.praveen.community.rewards.repository.RewardPointLedgerRepository;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.Mock; import org.mockito.junit.jupiter.MockitoExtension; import java.util.*; import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class RewardServiceTest {
 @Mock
 RewardPointLedgerRepository ledger; @Mock
    RewardCatalogRepository catalog;
 @AfterEach void clear(){
     TenantContext.clear();}
 @Test void awardRejectsDuplicateSource(){UUID tenant=UUID.randomUUID(),user=UUID.randomUUID();TenantContext.setTenantId(tenant);
     RewardPointLedger existing=new RewardPointLedger();when(ledger.findByTenantIdAndUserIdAndSourceKey(tenant,user,"PAYMENT:tx-1")).thenReturn(Optional.of(existing));
     RewardAwardRequest r=new RewardAwardRequest();r.setUserId(user);r.setPoints(10);r.setSourceType("PAYMENT");r.setSourceKey("tx-1");r.setDescription("Payment");assertThrows(IllegalArgumentException.class,()->new RewardService(ledger,catalog).award(r));verify(ledger,never()).save(any());}
 @Test void redeemIsIdempotentAndReturnsExistingEntry(){UUID tenant=UUID.randomUUID(),user=UUID.randomUUID();TenantContext.setTenantId(tenant);RewardPointLedger replay=new RewardPointLedger();when(ledger.findByTenantIdAndUserIdAndIdempotencyKey(tenant,user,"redeem:key-1")).thenReturn(Optional.of(replay));
     RewardRedeemRequest r=new RewardRedeemRequest();r.setIdempotencyKey("key-1");r.setCatalogItemId(UUID.randomUUID());assertSame(replay,new RewardService(ledger,catalog).redeem(user,r));verify(catalog,never()).findById(any());}
 @Test void redeemRejectsInsufficientBalance(){UUID tenant=UUID.randomUUID(),user=UUID.randomUUID();TenantContext.setTenantId(tenant);UUID itemId=UUID.randomUUID();
     RewardCatalogItem item=new RewardCatalogItem();item.setId(itemId);item.setTenantId(tenant);item.setActive(true);item.setPointsCost(100);when(ledger.findByTenantIdAndUserIdAndIdempotencyKey(tenant,user,"redeem:key-2")).thenReturn(Optional.empty());when(catalog.findById(itemId)).thenReturn(Optional.of(item));when(ledger.findByTenantIdAndUserId(tenant,user)).thenReturn(Collections.emptyList());RewardRedeemRequest r=new RewardRedeemRequest();r.setIdempotencyKey("key-2");r.setCatalogItemId(itemId);assertThrows(IllegalArgumentException.class,()->new RewardService(ledger,catalog).redeem(user,r));verify(ledger,never()).save(any());}
}
