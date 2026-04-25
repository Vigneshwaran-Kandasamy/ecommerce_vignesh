package com.vignesh.ecommerce.payment;

public record PaymentResult(boolean success, String paymentRef, String message) {

    public static PaymentResult success(String paymentRef) {
        return new PaymentResult(true, paymentRef, "ok");
    }

    public static PaymentResult failure(String message) {
        return new PaymentResult(false, null, message);
    }
}
