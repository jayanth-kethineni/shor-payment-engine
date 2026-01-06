package com.shor.payment.domain;

/**
 * Payment lifecycle status.
 * 
 * State Machine:
 * PENDING → PROCESSING → CONFIRMED → SETTLED
 *    ↓          ↓           ↓
 *  FAILED    FAILED      FAILED
 */
public enum PaymentStatus {
    /**
     * Payment request received, awaiting processing.
     */
    PENDING,
    
    /**
     * Stablecoin transaction submitted to blockchain, awaiting confirmation.
     */
    PROCESSING,
    
    /**
     * Blockchain transaction confirmed (N block confirmations received).
     */
    CONFIRMED,
    
    /**
     * Local currency disbursed to recipient's bank account.
     */
    SETTLED,
    
    /**
     * Payment failed at any stage (see reasonCodes for details).
     */
    FAILED
}
