package com.shor.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Immutable Payment domain model.
 * 
 * Represents a cross-border payment from USD to local currency via stablecoin settlement.
 * 
 * Design Decisions:
 * - Immutable (Java record) for thread safety
 * - All amounts in BigDecimal to avoid floating-point errors
 * - Idempotency key for duplicate prevention
 * - Status enum for clear state machine
 */
public record Payment(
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
    
    /**
     * Creates a new payment with PENDING status.
     */
    public static Payment create(
        String idempotencyKey,
        String fromCurrency,
        String toCurrency,
        BigDecimal fromAmount,
        BigDecimal toAmount,
        BigDecimal exchangeRate,
        String provider
    ) {
        Instant now = Instant.now();
        return new Payment(
            UUID.randomUUID(),
            idempotencyKey,
            fromCurrency,
            toCurrency,
            fromAmount,
            toAmount,
            exchangeRate,
            PaymentStatus.PENDING,
            null,
            provider,
            List.of(),
            now,
            now
        );
    }
    
    /**
     * Transitions payment to PROCESSING status with blockchain transaction hash.
     */
    public Payment withProcessing(String blockchainTxHash) {
        return new Payment(
            id,
            idempotencyKey,
            fromCurrency,
            toCurrency,
            fromAmount,
            toAmount,
            exchangeRate,
            PaymentStatus.PROCESSING,
            blockchainTxHash,
            provider,
            reasonCodes,
            createdAt,
            Instant.now()
        );
    }
    
    /**
     * Transitions payment to CONFIRMED status after blockchain confirmation.
     */
    public Payment withConfirmed() {
        return new Payment(
            id,
            idempotencyKey,
            fromCurrency,
            toCurrency,
            fromAmount,
            toAmount,
            exchangeRate,
            PaymentStatus.CONFIRMED,
            blockchainTxHash,
            provider,
            reasonCodes,
            createdAt,
            Instant.now()
        );
    }
    
    /**
     * Transitions payment to SETTLED status after local currency disbursement.
     */
    public Payment withSettled() {
        return new Payment(
            id,
            idempotencyKey,
            fromCurrency,
            toCurrency,
            fromAmount,
            toAmount,
            exchangeRate,
            PaymentStatus.SETTLED,
            blockchainTxHash,
            provider,
            reasonCodes,
            createdAt,
            Instant.now()
        );
    }
    
    /**
     * Transitions payment to FAILED status with reason codes.
     */
    public Payment withFailed(List<String> reasonCodes) {
        return new Payment(
            id,
            idempotencyKey,
            fromCurrency,
            toCurrency,
            fromAmount,
            toAmount,
            exchangeRate,
            PaymentStatus.FAILED,
            blockchainTxHash,
            provider,
            reasonCodes,
            createdAt,
            Instant.now()
        );
    }
    
    /**
     * Calculates effective exchange rate (toAmount / fromAmount).
     */
    public BigDecimal calculateEffectiveRate() {
        if (fromAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return toAmount.divide(fromAmount, 8, java.math.RoundingMode.HALF_UP);
    }
}
