package com.praveen.community.finance.service;
import com.praveen.community.exception.ResourceNotFoundException; import com.praveen.community.finance.dto.*;
import com.praveen.community.finance.entity.*; import com.praveen.community.finance.repository.*;
import com.praveen.community.finance.dto.*;
import com.praveen.community.finance.entity.Contribution;
import com.praveen.community.finance.entity.MaintenanceBill;
import com.praveen.community.finance.entity.PaymentStatus;
import com.praveen.community.finance.entity.PaymentTransaction;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.finance.repository.ContributionRepository;
import com.praveen.community.finance.repository.MaintenanceBillRepository;
import com.praveen.community.finance.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.Instant; import java.util.List; import java.util.UUID; import java.util.stream.Collectors;
@Service @RequiredArgsConstructor public class FinanceService {
    private final PaymentTransactionRepository payments; private final MaintenanceBillRepository bills; private final ContributionRepository contributions; private final PaymentGateway gateway;
    @Transactional public PaymentResponse initiate(UUID userId, PaymentRequest request) {
        UUID tenant = TenantContext.requireTenantId();
        PaymentTransaction p = payments.findByTenantIdAndIdempotencyKey(tenant, request.getIdempotencyKey()).orElseGet(PaymentTransaction::new);
        if (p.getId() == null) { p.setTenantId(tenant); p.setUserId(userId); p.setAmount(request.getAmount()); p.setIdempotencyKey(request.getIdempotencyKey()); p.setPayableType(request.getPayableType()); p.setPayableId(request.getPayableId()); p.setStatus(PaymentStatus.PENDING); p.setCreatedAt(Instant.now()); p = payments.save(p); p.setProviderReference(gateway.createPayment(p)); p = payments.save(p); }
        else if (!userId.equals(p.getUserId()) || p.getAmount().compareTo(request.getAmount()) != 0) { throw new IllegalArgumentException("Idempotency key is already used with different payment details"); }
        return response(p);
    }
    public List<BillResponse> bills(UUID userId) { return bills.findByTenantIdAndResidentIdOrderByDueDateDesc(TenantContext.requireTenantId(), userId).stream().map(this::bill).collect(Collectors.toList()); }
    @Transactional public ContributionResponse createContribution(UUID userId, ContributionRequest request) { Contribution c = new Contribution(); c.setTenantId(TenantContext.requireTenantId()); c.setCreatedBy(userId); c.setVillaId(request.getVillaId()); c.setResidentId(request.getResidentId()); c.setTitle(request.getTitle()); c.setAmount(request.getAmount()); c.setDueDate(request.getDueDate()); c.setStatus(PaymentStatus.PENDING); c.setCreatedAt(Instant.now()); return contribution(contributions.save(c)); }
    public List<ContributionResponse> contributions(UUID userId) { return contributions.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId()).stream().filter(c -> c.getResidentId() == null || userId.equals(c.getResidentId())).map(this::contribution).collect(Collectors.toList()); }
    @Transactional public PaymentResponse processCallback(PaymentCallbackRequest request) {
        PaymentTransaction p = payments.findById(request.getTransactionId()).orElseThrow(() -> new ResourceNotFoundException("Payment transaction not found"));
        if (!TenantContext.requireTenantId().equals(p.getTenantId())) throw new ResourceNotFoundException("Payment transaction not found");
        if (p.getStatus() != PaymentStatus.PENDING) return response(p);
        PaymentCallbackResult result = gateway.verifyCallback(request.getProviderReference(), request.getAmount(), request.getStatus(), request.getSignature());
        if (!p.getProviderReference().equals(result.getProviderReference()) || p.getAmount().compareTo(result.getAmount()) != 0) throw new IllegalArgumentException("Payment callback does not match transaction");
        p.setStatus(result.getStatus()); p.setCallbackProcessedAt(Instant.now());
        if (result.getStatus() == PaymentStatus.SUCCESS) { p.setReceiptNumber("RCPT-" + p.getId()); updatePayable(p); }
        return response(payments.save(p));
    }
    public List<PaymentResponse> payments(UUID userId) {
        return payments.findByTenantIdAndUserIdOrderByCreatedAtDesc(TenantContext.requireTenantId(), userId)
                .stream().map(this::response).collect(Collectors.toList());
    }
    @Transactional public BillResponse createBill(BillCreateRequest request) { MaintenanceBill b = new MaintenanceBill(); b.setTenantId(TenantContext.requireTenantId()); b.setVillaId(request.getVillaId()); b.setResidentId(request.getResidentId()); b.setBillingPeriod(request.getBillingPeriod()); b.setAmount(request.getAmount()); b.setWaterCharge(request.getWaterCharge()); b.setElectricityCharge(request.getElectricityCharge()); b.setPenalty(request.getPenalty()); b.setDueDate(request.getDueDate()); b.setStatus(PaymentStatus.PENDING); return bill(bills.save(b)); }
    private void updatePayable(PaymentTransaction p) {
        if (p.getPayableId() == null || p.getPayableType() == null) {
            return;
        }
        String type = p.getPayableType().trim().toUpperCase();
        if ("BILL".equals(type) || "MAINTENANCE_BILL".equals(type)) {
            MaintenanceBill b = bills.findById(p.getPayableId()).orElse(null);
            if (b != null && TenantContext.requireTenantId().equals(b.getTenantId())) {
                b.setStatus(PaymentStatus.SUCCESS);
                bills.save(b);
            }
        } else if ("CONTRIBUTION".equals(type)) {
            Contribution c = contributions.findById(p.getPayableId()).orElse(null);
            if (c != null && TenantContext.requireTenantId().equals(c.getTenantId())) {
                c.setStatus(PaymentStatus.SUCCESS);
                contributions.save(c);
            }
        }
    }
    private PaymentResponse response(PaymentTransaction p) { return new PaymentResponse(p.getId(), p.getAmount(), p.getStatus(), p.getProviderReference(), p.getReceiptNumber()); }
    private BillResponse bill(MaintenanceBill b) { return new BillResponse(b.getId(), b.getBillingPeriod(), b.getAmount(), b.getWaterCharge(), b.getElectricityCharge(), b.getPenalty(), b.getDueDate(), b.getStatus()); }
    private ContributionResponse contribution(Contribution c) { return new ContributionResponse(c.getId(), c.getTitle(), c.getAmount(), c.getDueDate(), c.getCreatedAt(), c.getStatus()); }
}
