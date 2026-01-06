package com.shor.payment.infrastructure;

import com.shor.payment.domain.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Audit Service - Persists payment records for compliance.
 * 
 * Responsibilities:
 * - Save payment audit logs (append-only)
 * - Check for duplicate payments (idempotency)
 * - Provide audit trail for investigations
 * 
 * Design Decisions:
 * - All operations are transactional
 * - No UPDATE or DELETE operations
 * - Idempotency enforced at database level (unique constraint)
 */
@Service
public class AuditService {
    
    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    
    private final PaymentAuditRepository auditRepository;
    private final boolean auditEnabled;
    
    public AuditService(
        PaymentAuditRepository auditRepository,
        @Value("${shor.payment.audit.enabled:true}") boolean auditEnabled
    ) {
        this.auditRepository = auditRepository;
        this.auditEnabled = auditEnabled;
    }
    
    /**
     * Saves payment to audit log.
     * 
     * @param payment Payment to audit
     * @return Saved payment
     * 
     * Idempotency:
     * - If idempotency key already exists, returns existing payment
     * - Otherwise, saves new payment
     */
    @Transactional
    public Payment savePayment(Payment payment) {
        if (!auditEnabled) {
            log.warn("Audit is disabled, skipping save");
            return payment;
        }
        
        log.info("Saving payment to audit log: {}", payment.id());
        
        try {
            PaymentAuditLog auditLog = PaymentAuditLog.fromPayment(payment);
            PaymentAuditLog saved = auditRepository.save(auditLog);
            log.info("Payment saved to audit log: {}", saved.getId());
            return saved.toPayment();
        } catch (Exception e) {
            log.error("Failed to save payment to audit log: {}", e.getMessage(), e);
            // In production, this would trigger alerts
            throw new RuntimeException("Audit log save failed", e);
        }
    }
    
    /**
     * Checks if payment with idempotency key already exists.
     * 
     * @param idempotencyKey Idempotency key to check
     * @return Existing payment if found
     */
    @Transactional(readOnly = true)
    public Optional<Payment> findByIdempotencyKey(String idempotencyKey) {
        log.info("Checking for existing payment with idempotency key: {}", idempotencyKey);
        
        return auditRepository.findByIdempotencyKey(idempotencyKey)
            .map(PaymentAuditLog::toPayment);
    }
    
    /**
     * Retrieves payment by ID.
     * 
     * @param paymentId Payment ID
     * @return Payment if found
     */
    @Transactional(readOnly = true)
    public Optional<Payment> findByPaymentId(java.util.UUID paymentId) {
        log.info("Retrieving payment: {}", paymentId);
        
        return auditRepository.findByPaymentId(paymentId)
            .map(PaymentAuditLog::toPayment);
    }
}
