package com.praveen.community.finance.service;
import com.praveen.community.finance.entity.PaymentStatus;
import com.praveen.community.finance.entity.PaymentTransaction; import org.springframework.context.annotation.Profile; import org.springframework.stereotype.Component;
@Component @Profile("!phonepe") public class MockPaymentGateway implements PaymentGateway {
    public String createPayment(PaymentTransaction transaction) { return "MOCK-" + transaction.getId(); }
    public PaymentCallbackResult verifyCallback(String reference, java.math.BigDecimal amount,
                                                PaymentStatus status,
                                                String signature) {
        if (reference == null || !reference.startsWith("MOCK-") || signature == null || signature.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid payment callback");
        }
        return new PaymentCallbackResult(reference, amount, status);
    }
}
