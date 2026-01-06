package com.shor.payment.infrastructure;

import com.shor.payment.domain.Payment;
import com.shor.payment.domain.PaymentStatus;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Payment Audit Log - Immutable record of all payment transactions.
 * 
 * Design Decisions:
 * - Append-only (no UPDATE or DELETE operations)
 * - Every payment state change creates a new audit record
 * - Idempotency key ensures no duplicate payments
 * - Stores complete payment details for compliance
 * 
 * Compliance Requirements:
 * - 7-year retention period
 * - Immutable audit trail
 * - Deterministic replay capability
 */
@Entity
@Table(name = "payment_audit_log", indexes = {
    @Index(name = "idx_idempotency_key", columnList = "idempotency_key", unique = true),
    @Index(name = "idx_payment_id", columnList = "payment_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
public class PaymentAuditLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;
    
    @Column(name = "idempotency_key", nullable = false, unique = true, length = 255)
    private String idempotencyKey;
    
    @Column(name = "from_currency", nullable = false, length = 3)
    private String fromCurrency;
    
    @Column(name = "to_currency", nullable = false, length = 3)
    private String toCurrency;
    
    @Column(name = "from_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal fromAmount;
    
    @Column(name = "to_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal toAmount;
    
    @Column(name = "exchange_rate", nullable = false, precision = 19, scale = 8)
    private BigDecimal exchangeRate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private PaymentStatus status;
    
    @Column(name = "blockchain_tx_hash", length = 255)
    private String blockchainTxHash;
    
    @Column(name = "provider", nullable = false, length = 50)
    private String provider;
    
    @Column(name = "reason_codes", columnDefinition = "TEXT")
    private String reasonCodes;  // JSON array stored as text
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    // Default constructor for JPA
    protected PaymentAuditLog() {}
    
    /**
     * Creates audit log from Payment domain model.
     */
    public static PaymentAuditLog fromPayment(Payment payment) {
        PaymentAuditLog log = new PaymentAuditLog();
        log.paymentId = payment.id();
        log.idempotencyKey = payment.idempotencyKey();
        log.fromCurrency = payment.fromCurrency();
        log.toCurrency = payment.toCurrency();
        log.fromAmount = payment.fromAmount();
        log.toAmount = payment.toAmount();
        log.exchangeRate = payment.exchangeRate();
        log.status = payment.status();
        log.blockchainTxHash = payment.blockchainTxHash();
        log.provider = payment.provider();
        log.reasonCodes = String.join(",", payment.reasonCodes());
        return log;
    }
    
    /**
     * Converts audit log back to Payment domain model.
     */
    public Payment toPayment() {
        List<String> codes = reasonCodes != null && !reasonCodes.isEmpty()
            ? List.of(reasonCodes.split(","))
            : List.of();
        
        return new Payment(
            paymentId,
            idempotencyKey,
            fromCurrency,
            toCurrency,
            fromAmount,
            toAmount,
            exchangeRate,
            status,
            blockchainTxHash,
            provider,
            codes,
            createdAt,
            updatedAt
        );
    }
    
    // Getters
    public UUID getId() { return id; }
    public UUID getPaymentId() { return paymentId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getFromCurrency() { return fromCurrency; }
    public String getToCurrency() { return toCurrency; }
    public BigDecimal getFromAmount() { return fromAmount; }
    public BigDecimal getToAmount() { return toAmount; }
    public BigDecimal getExchangeRate() { return exchangeRate; }
    public PaymentStatus getStatus() { return status; }
    public String getBlockchainTxHash() { return blockchainTxHash; }
    public String getProvider() { return provider; }
    public String getReasonCodes() { return reasonCodes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
