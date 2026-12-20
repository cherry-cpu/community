package com.praveen.community.bulk.service;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.bulk.dto.BulkPurchaseResponse;
import com.praveen.community.bulk.dto.ParticipationRequest;
import com.praveen.community.bulk.entity.BulkPurchase;
import com.praveen.community.bulk.entity.BulkPurchaseParticipation;
import com.praveen.community.bulk.entity.BulkPurchaseStatus;
import com.praveen.community.bulk.repository.BulkPurchaseParticipationRepository;
import com.praveen.community.bulk.repository.BulkPurchaseRepository;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.Mock; import org.mockito.junit.jupiter.MockitoExtension; import java.math.BigDecimal; import java.time.Instant; import java.util.*; import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class BulkPurchaseServiceTest {
 @Mock
 BulkPurchaseRepository purchases; @Mock
    BulkPurchaseParticipationRepository participation;
 @AfterEach void clear(){
     TenantContext.clear();}
 @Test void participationRecalculatesTotalsAndSavings(){UUID tenant=UUID.randomUUID(),purchaseId=UUID.randomUUID(),user=UUID.randomUUID();TenantContext.setTenantId(tenant);
     BulkPurchase p=purchase(purchaseId,tenant);when(purchases.findById(purchaseId)).thenReturn(Optional.of(p));when(participation.findByTenantIdAndPurchaseIdAndResidentId(tenant,purchaseId,user)).thenReturn(Optional.empty());when(participation.save(any())).thenAnswer(i->i.getArgument(0));
     BulkPurchaseParticipation row=new BulkPurchaseParticipation();row.setQuantity(new BigDecimal("2.000"));row.setAmount(new BigDecimal("20.00"));when(participation.findByTenantIdAndPurchaseId(tenant,purchaseId)).thenReturn(Arrays.asList(row));
     ParticipationRequest r=new ParticipationRequest();r.setQuantity(new BigDecimal("2"));
     BulkPurchaseResponse result=new BulkPurchaseService(purchases,participation).participate(user,purchaseId,r);assertEquals(new BigDecimal("2.000"),result.getTotalQuantity());assertEquals(new BigDecimal("20.00"),result.getTotalAmount());assertEquals(new BigDecimal("10.00"),result.getSavings());}
 @Test void rejectsParticipationAfterDeadline(){UUID tenant=UUID.randomUUID(),id=UUID.randomUUID();TenantContext.setTenantId(tenant);BulkPurchase p=purchase(id,tenant);p.setDeadline(Instant.now().minusSeconds(1));when(purchases.findById(id)).thenReturn(Optional.of(p));ParticipationRequest r=new ParticipationRequest();r.setQuantity(BigDecimal.ONE);assertThrows(IllegalArgumentException.class,()->new BulkPurchaseService(purchases,participation).participate(UUID.randomUUID(),id,r));verifyNoInteractions(participation);}
 private BulkPurchase purchase(UUID id,UUID tenant){BulkPurchase p=new BulkPurchase();p.setId(id);p.setTenantId(tenant);p.setStatus(BulkPurchaseStatus.OPEN);p.setUnitPrice(new BigDecimal("10.000"));p.setMarketUnitPrice(new BigDecimal("15.000"));p.setDeadline(Instant.now().plusSeconds(3600));p.setTitle("Rice");p.setCategory("Groceries");p.setUnitName("KG");return p;}
}
