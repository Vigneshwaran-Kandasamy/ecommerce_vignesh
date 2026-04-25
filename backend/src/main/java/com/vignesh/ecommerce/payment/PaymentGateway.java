package com.vignesh.ecommerce.payment;

/**
 * Future-proofing seam. v1 ships {@link NoopPaymentGateway}; later versions
 * will provide real implementations (e.g. Stripe) selected via Spring profile.
 */
public interface PaymentGateway {

    PaymentResult charge(PaymentRequest request);

    PaymentResult refund(String paymentRef);
}
