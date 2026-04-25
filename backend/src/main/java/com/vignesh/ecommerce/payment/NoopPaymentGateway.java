package com.vignesh.ecommerce.payment;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Default no-op gateway for v1: no real money moves. Returns a synthetic
 * "OFFLINE-..." reference so the order can be marked PAID immediately.
 * Replace via Spring profile when a real gateway is integrated.
 */
@Component
public class NoopPaymentGateway implements PaymentGateway {

    @Override
    public PaymentResult charge(PaymentRequest request) {
        return PaymentResult.success("OFFLINE-" + UUID.randomUUID());
    }

    @Override
    public PaymentResult refund(String paymentRef) {
        return PaymentResult.success(paymentRef);
    }
}
