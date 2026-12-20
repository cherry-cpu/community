package com.praveen.community.bulk.service;
import com.praveen.community.bulk.dto.*; import com.praveen.community.bulk.entity.*; import com.praveen.community.bulk.repository.*;
import com.praveen.community.bulk.dto.BulkPurchaseRequest;
import com.praveen.community.bulk.dto.BulkPurchaseResponse;
import com.praveen.community.bulk.dto.ParticipationRequest;
import com.praveen.community.bulk.entity.BulkPurchase;
import com.praveen.community.bulk.entity.BulkPurchaseParticipation;
import com.praveen.community.bulk.entity.BulkPurchaseStatus;
import com.praveen.community.exception.ResourceNotFoundException; import com.praveen.community.tenant.TenantContext;
import com.praveen.community.bulk.repository.BulkPurchaseParticipationRepository;
import com.praveen.community.bulk.repository.BulkPurchaseRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.math.BigDecimal; import java.math.RoundingMode; import java.time.Instant; import java.util.*; import java.util.stream.Collectors;
@Service @RequiredArgsConstructor public class BulkPurchaseService {
 private final BulkPurchaseRepository purchases; private final BulkPurchaseParticipationRepository participation;
 @Transactional public BulkPurchaseResponse create(UUID user, BulkPurchaseRequest r){if(!r.getDeadline().isAfter(Instant.now()))throw new IllegalArgumentException("Deadline must be in the future");
     BulkPurchase p=new BulkPurchase();p.setTenantId(TenantContext.requireTenantId());p.setCreatedBy(user);p.setTitle(r.getTitle());p.setCategory(r.getCategory());p.setUnitPrice(money(r.getUnitPrice(),3));p.setMarketUnitPrice(money(r.getMarketUnitPrice(),3));p.setUnitName(r.getUnitName());p.setDeadline(r.getDeadline());p.setDeliveryDate(r.getDeliveryDate());p.setVendorDetails(r.getVendorDetails());p.setStatus(BulkPurchaseStatus.OPEN);p.setCreatedAt(Instant.now());return response(purchases.save(p));}
 public List<BulkPurchaseResponse> list(){return purchases.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId()).stream().map(this::response).collect(Collectors.toList());}
 @Transactional public BulkPurchaseResponse participate(UUID user, UUID id, ParticipationRequest r){BulkPurchase p=owned(id);if(p.getStatus()!=BulkPurchaseStatus.OPEN)throw new IllegalArgumentException("Bulk purchase is closed");if(!Instant.now().isBefore(p.getDeadline()))throw new IllegalArgumentException("Purchase deadline has passed");
     BulkPurchaseParticipation x=participation.findByTenantIdAndPurchaseIdAndResidentId(TenantContext.requireTenantId(),id,user).orElseGet(BulkPurchaseParticipation::new);x.setTenantId(TenantContext.requireTenantId());x.setPurchaseId(id);x.setResidentId(user);x.setQuantity(money(r.getQuantity(),3));x.setAmount(money(p.getUnitPrice().multiply(x.getQuantity()),2));x.setCreatedAt(x.getCreatedAt()==null?Instant.now():x.getCreatedAt());participation.save(x);return response(p);}
 @Transactional public BulkPurchaseResponse close(UUID id){BulkPurchase p=owned(id);p.setStatus(BulkPurchaseStatus.CLOSED);return response(purchases.save(p));}
 private BulkPurchase owned(UUID id){return purchases.findById(id).filter(p->TenantContext.requireTenantId().equals(p.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Bulk purchase not found"));}
 private BulkPurchaseResponse response(BulkPurchase p){List<BulkPurchaseParticipation> rows=participation.findByTenantIdAndPurchaseId(TenantContext.requireTenantId(),p.getId());BigDecimal qty=rows.stream().map(BulkPurchaseParticipation::getQuantity).reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal amount=rows.stream().map(BulkPurchaseParticipation::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal savings=money(p.getMarketUnitPrice().subtract(p.getUnitPrice()).multiply(qty),2);return new BulkPurchaseResponse(p.getId(),p.getTitle(),p.getCategory(),p.getUnitPrice(),p.getMarketUnitPrice(),p.getUnitName(),p.getDeadline(),p.getDeliveryDate(),p.getStatus(),qty,amount,savings);}
 private BigDecimal money(BigDecimal value,int scale){return value.setScale(scale,RoundingMode.HALF_UP);}
}
