package com.praveen.community.finance.controller;
import com.praveen.community.finance.dto.*;
import com.praveen.community.finance.dto.*;
import com.praveen.community.finance.service.FinanceService; import lombok.RequiredArgsConstructor; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid; import java.util.List; import java.util.UUID;
@RestController @RequestMapping("/api/finance") @RequiredArgsConstructor public class FinanceController {
    private final FinanceService service;
    @PostMapping("/payments") @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public PaymentResponse pay(Authentication a, @Valid @RequestBody PaymentRequest r) { return service.initiate(id(a), r); }
    @GetMapping("/payments") @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public List<PaymentResponse> payments(Authentication a) { return service.payments(id(a)); }
    @GetMapping("/bills") @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public List<BillResponse> bills(Authentication a) { return service.bills(id(a)); }
    @PostMapping("/contributions") @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public ContributionResponse createContribution(Authentication a, @Valid @RequestBody ContributionRequest r) { return service.createContribution(id(a), r); }
    @GetMapping("/contributions") @org.springframework.security.access.prepost.PreAuthorize("!hasAnyRole('SECURITY','VENDOR')") public List<ContributionResponse> contributions(Authentication a) { return service.contributions(id(a)); }
    @PostMapping("/payments/callback") public PaymentResponse callback(@Valid @RequestBody PaymentCallbackRequest r) { return service.processCallback(r); }
    @PostMapping("/bills") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public BillResponse createBill(@Valid @RequestBody BillCreateRequest r) { return service.createBill(r); }
    private UUID id(Authentication a) { return UUID.fromString(a.getName()); }
}
