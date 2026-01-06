package com.shor.payment.domain;

import com.shor.payment.engine.ExchangeRateService;
import com.shor.payment.engine.StablecoinProvider;
import com.shor.payment.engine.StablecoinService;
import com.shor.payment.infrastructure.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Payment Service - Orchestrates the entire payment flow.
 * 
 * Responsibilities:
 * - Initiate payments with idempotency
 * - Process stablecoin settlements
 * - Monitor blockchain confirmations
 * - Handle failures gracefully
 * 
 * Payment Flow:
 * 1. Check idempotency (prevent duplicates)
 * 2. Lock exchange rate
 * 3. Calculate amounts
 * 4. Submit stablecoin transaction
 * 5. Monitor confirmation
 * 6. Settle to local currency
 * 7. Audit trail
 */
@Service
public class PaymentService {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    
    private final StablecoinService stablecoinService;
    private final ExchangeRateService exchangeRateService;
    private final AuditService auditService;
    
    public PaymentService(
        StablecoinService stablecoinService,
        ExchangeRateService exchangeRateService,
        AuditService auditService
    ) {
        this.stablecoinService = stablecoinService;
        this.exchangeRateService = exchangeRateService;
        this.auditService = auditService;
    }
    
    /**
     * Initiates a new payment.
     * 
     * @param request Payment request
     * @return Payment result
     * 
     * Idempotency:
     * - If idempotency key exists, returns cached result
     * - Otherwise, processes new payment
     */
    public Payment initiatePayment(PaymentRequest request) {
        log.info("Initiating payment: {} {} -> {} (idempotency: {})",
            request.amount(), request.fromCurrency(), request.toCurrency(), request.idempotencyKey());
        
        // Step 1: Check idempotency
        Optional<Payment> existing = auditService.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            log.info("Payment already exists (idempotent), returning cached result");
            return existing.get();
        }
        
        // Step 2: Lock exchange rate
        BigDecimal exchangeRate = exchangeRateService.lockRate(
            request.fromCurrency(),
            request.toCurrency(),
            request.idempotencyKey()
        );
        
        // Step 3: Calculate target amount
        BigDecimal toAmount = exchangeRateService.convert(
            request.amount(),
            request.fromCurrency(),
            request.toCurrency()
        );
        
        // Step 4: Select optimal stablecoin provider
        StablecoinProvider provider = StablecoinProvider.selectOptimal(
            request.amount().doubleValue()
        );
        
        // Step 5: Create payment
        Payment payment = Payment.create(
            request.idempotencyKey(),
            request.fromCurrency(),
            request.toCurrency(),
            request.amount(),
            toAmount,
            exchangeRate,
            provider.name()
        );
        
        // Step 6: Save to audit log
        payment = auditService.savePayment(payment);
        
        log.info("Payment initiated: {}", payment.id());
        return payment;
    }
    
    /**
     * Processes payment by submitting stablecoin transaction.
     * 
     * @param paymentId Payment ID
     * @return Updated payment
     */
    public Payment processPayment(UUID paymentId) {
        log.info("Processing payment: {}", paymentId);
        
        // Retrieve payment
        Payment payment = auditService.findByPaymentId(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        
        // Verify payment is in PENDING status
        if (payment.status() != PaymentStatus.PENDING) {
            log.warn("Payment {} is not in PENDING status: {}", paymentId, payment.status());
            return payment;
        }
        
        try {
            // Submit stablecoin transaction
            StablecoinProvider provider = StablecoinProvider.valueOf(payment.provider());
            String txHash = stablecoinService.submitTransaction(
                provider,
                "0xSenderAddress",  // In production, from company wallet
                "0xRecipientAddress",  // In production, from employee wallet
                payment.fromAmount()
            );
            
            // Update payment status
            payment = payment.withProcessing(txHash);
            payment = auditService.savePayment(payment);
            
            log.info("Payment processed: {} (tx: {})", paymentId, txHash);
            return payment;
            
        } catch (Exception e) {
            log.error("Payment processing failed: {}", e.getMessage(), e);
            
            // Mark payment as failed
            payment = payment.withFailed(List.of("STABLECOIN_TRANSACTION_FAILED", e.getMessage()));
            payment = auditService.savePayment(payment);
            
            throw new RuntimeException("Payment processing failed", e);
        }
    }
    
    /**
     * Confirms payment by checking blockchain confirmation.
     * 
     * @param paymentId Payment ID
     * @return Updated payment
     */
    public Payment confirmPayment(UUID paymentId) {
        log.info("Confirming payment: {}", paymentId);
        
        // Retrieve payment
        Payment payment = auditService.findByPaymentId(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        
        // Verify payment is in PROCESSING status
        if (payment.status() != PaymentStatus.PROCESSING) {
            log.warn("Payment {} is not in PROCESSING status: {}", paymentId, payment.status());
            return payment;
        }
        
        try {
            // Check blockchain confirmation
            boolean confirmed = stablecoinService.isTransactionConfirmed(
                payment.blockchainTxHash(),
                12  // Required confirmations
            );
            
            if (confirmed) {
                // Update payment status
                payment = payment.withConfirmed();
                payment = auditService.savePayment(payment);
                
                log.info("Payment confirmed: {}", paymentId);
            } else {
                log.info("Payment {} not yet confirmed, waiting...", paymentId);
            }
            
            return payment;
            
        } catch (Exception e) {
            log.error("Payment confirmation failed: {}", e.getMessage(), e);
            
            // Mark payment as failed
            payment = payment.withFailed(List.of("BLOCKCHAIN_CONFIRMATION_FAILED", e.getMessage()));
            payment = auditService.savePayment(payment);
            
            throw new RuntimeException("Payment confirmation failed", e);
        }
    }
    
    /**
     * Settles payment by disbursing local currency.
     * 
     * @param paymentId Payment ID
     * @return Updated payment
     */
    public Payment settlePayment(UUID paymentId) {
        log.info("Settling payment: {}", paymentId);
        
        // Retrieve payment
        Payment payment = auditService.findByPaymentId(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        
        // Verify payment is in CONFIRMED status
        if (payment.status() != PaymentStatus.CONFIRMED) {
            log.warn("Payment {} is not in CONFIRMED status: {}", paymentId, payment.status());
            return payment;
        }
        
        try {
            // In production, this would:
            // 1. Convert USDC to local currency via fiat on-ramp
            // 2. Disburse to employee's bank account
            // 3. Wait for settlement confirmation
            
            // For demo, simulate instant settlement
            log.info("Disbursing {} {} to recipient", payment.toAmount(), payment.toCurrency());
            
            // Update payment status
            payment = payment.withSettled();
            payment = auditService.savePayment(payment);
            
            log.info("Payment settled: {}", paymentId);
            return payment;
            
        } catch (Exception e) {
            log.error("Payment settlement failed: {}", e.getMessage(), e);
            
            // Mark payment as failed
            payment = payment.withFailed(List.of("SETTLEMENT_FAILED", e.getMessage()));
            payment = auditService.savePayment(payment);
            
            throw new RuntimeException("Payment settlement failed", e);
        }
    }
    
    /**
     * Finds payment by ID.
     * 
     * @param paymentId Payment ID
     * @return Payment if found
     */
    public Optional<Payment> findByPaymentId(UUID paymentId) {
        return auditService.findByPaymentId(paymentId);
    }
    
    /**
     * Executes complete payment flow (initiate → process → confirm → settle).
     * 
     * @param request Payment request
     * @return Final payment
     */
    public Payment executePayment(PaymentRequest request) {
        log.info("Executing complete payment flow");
        
        // Step 1: Initiate
        Payment payment = initiatePayment(request);
        
        // Step 2: Process
        payment = processPayment(payment.id());
        
        // Step 3: Confirm
        payment = confirmPayment(payment.id());
        
        // Step 4: Settle
        payment = settlePayment(payment.id());
        
        log.info("Payment flow complete: {} (status: {})", payment.id(), payment.status());
        return payment;
    }
}
