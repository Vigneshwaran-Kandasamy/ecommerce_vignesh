package com.vignesh.ecommerce.payment;

public record PaymentRequest(Long orderId, long amountCents, String currency) {
}
