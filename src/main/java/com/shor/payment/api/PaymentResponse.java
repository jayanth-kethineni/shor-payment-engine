package com.shor.payment.api;

import com.shor.payment.domain.Payment;
import com.shor.payment.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Payment Response DTO - API response for payment operations.
 */
public record PaymentResponse(
    UUID id,
    String idempotencyKey,
    String fromCurrency,
    String toCurrency,
    BigDecimal fromAmount,
    BigDecimal toAmount,
    BigDecimal exchangeRate,
    PaymentStatus status,
    String blockchainTxHash,
    String provider,
    List<String> reasonCodes,
    Instant createdAt,
    Instant updatedAt
) {
    public static PaymentResponse fromPayment(Payment payment) {
        return new PaymentResponse(
            payment.id(),
            payment.idempotencyKey(),
            payment.fromCurrency(),
            payment.toCurrency(),
            payment.fromAmount(),
            payment.toAmount(),
            payment.exchangeRate(),
            payment.status(),
            payment.blockchainTxHash(),
            payment.provider(),
            payment.reasonCodes(),
            payment.createdAt(),
            payment.updatedAt()
        );
    }
}
