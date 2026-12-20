package com.praveen.community.finance.service;

import com.praveen.community.finance.entity.PaymentStatus;
import java.math.BigDecimal;

public class PaymentCallbackResult {
    private final String providerReference;
    private final BigDecimal amount;
    private final PaymentStatus status;

    public PaymentCallbackResult(String providerReference, BigDecimal amount, PaymentStatus status) {
        this.providerReference = providerReference;
        this.amount = amount;
        this.status = status;
    }

    public String getProviderReference() { return providerReference; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
}
