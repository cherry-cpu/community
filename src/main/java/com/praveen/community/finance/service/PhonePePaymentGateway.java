package com.praveen.community.finance.service;
import com.praveen.community.finance.entity.PaymentStatus;
import com.praveen.community.finance.entity.PaymentTransaction; import org.springframework.context.annotation.Profile; import org.springframework.stereotype.Component;
@Component @Profile("phonepe") public class PhonePePaymentGateway implements PaymentGateway {
    public String createPayment(PaymentTransaction transaction) {
        throw new UnsupportedOperationException("PhonePe adapter requires merchant credentials and callback configuration");
    }
    public PaymentCallbackResult verifyCallback(String reference, java.math.BigDecimal amount,
                                                PaymentStatus status,
                                                String signature) {
        throw new UnsupportedOperationException("PhonePe callback verification is not configured");
    }
}
