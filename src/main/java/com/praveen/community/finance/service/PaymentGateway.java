package com.praveen.community.finance.service;
import com.praveen.community.finance.entity.PaymentTransaction;
import com.praveen.community.finance.entity.PaymentStatus;
public interface PaymentGateway {
    String createPayment(PaymentTransaction transaction);
    PaymentCallbackResult verifyCallback(String providerReference, java.math.BigDecimal amount,
                                         PaymentStatus status, String signature);
}
