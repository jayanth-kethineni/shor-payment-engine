package com.shor.payment.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Payment Audit Log.
 * 
 * Design Decisions:
 * - No UPDATE or DELETE methods (append-only)
 * - Idempotency key lookup for duplicate detection
 * - Payment ID lookup for history queries
 */
@Repository
public interface PaymentAuditRepository extends JpaRepository<PaymentAuditLog, UUID> {
    
    /**
     * Finds payment by idempotency key.
     * 
     * Used for:
     * - Duplicate detection
     * - Idempotent retries
     * 
     * @param idempotencyKey Unique idempotency key
     * @return Payment audit log if exists
     */
    Optional<PaymentAuditLog> findByIdempotencyKey(String idempotencyKey);
    
    /**
     * Finds payment by payment ID.
     * 
     * Used for:
     * - Payment status queries
     * - Compliance investigations
     * 
     * @param paymentId Payment UUID
     * @return Payment audit log if exists
     */
    Optional<PaymentAuditLog> findByPaymentId(UUID paymentId);
}
