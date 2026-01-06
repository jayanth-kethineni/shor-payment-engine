package com.shor.payment.domain;

import java.math.BigDecimal;

/**
 * Payment Request - Input for payment initiation.
 * 
 * @param idempotencyKey Unique key for duplicate prevention
 * @param fromCurrency Source currency (e.g., "USD")
 * @param toCurrency Target currency (e.g., "INR")
 * @param amount Amount in source currency
 */
public record PaymentRequest(
    String idempotencyKey,
    String fromCurrency,
    String toCurrency,
    BigDecimal amount
) {
    public PaymentRequest {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }
        if (fromCurrency == null || fromCurrency.length() != 3) {
            throw new IllegalArgumentException("Invalid from currency");
        }
        if (toCurrency == null || toCurrency.length() != 3) {
            throw new IllegalArgumentException("Invalid to currency");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
