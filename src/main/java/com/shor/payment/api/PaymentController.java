package com.shor.payment.api;

import com.shor.payment.domain.Payment;
import com.shor.payment.domain.PaymentRequest;
import com.shor.payment.domain.PaymentService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Payment API Controller - REST endpoints for payment operations.
 * 
 * Endpoints:
 * - POST /api/payments - Initiate payment
 * - POST /api/payments/{id}/execute - Execute complete payment flow
 * - GET /api/payments/{id} - Get payment status
 * 
 * Metrics:
 * - payment_initiated_total - Total payments initiated
 * - payment_succeeded_total - Total successful payments
 * - payment_failed_total - Total failed payments
 * - payment_duration_seconds - Payment processing duration
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    
    private final PaymentService paymentService;
    private final Counter paymentsInitiated;
    private final Counter paymentsSucceeded;
    private final Counter paymentsFailed;
    private final Timer paymentDuration;
    
    public PaymentController(PaymentService paymentService, MeterRegistry meterRegistry) {
        this.paymentService = paymentService;
        
        // Initialize Prometheus metrics
        this.paymentsInitiated = Counter.builder("payment_initiated_total")
            .description("Total number of payments initiated")
            .register(meterRegistry);
        
        this.paymentsSucceeded = Counter.builder("payment_succeeded_total")
            .description("Total number of successful payments")
            .register(meterRegistry);
        
        this.paymentsFailed = Counter.builder("payment_failed_total")
            .description("Total number of failed payments")
            .register(meterRegistry);
        
        this.paymentDuration = Timer.builder("payment_duration_seconds")
            .description("Payment processing duration")
            .register(meterRegistry);
    }
    
    /**
     * Initiates a new payment.
     * 
     * POST /api/payments
     * 
     * Request Body:
     * {
     *   "idempotencyKey": "uuid",
     *   "fromCurrency": "USD",
     *   "toCurrency": "INR",
     *   "amount": 1000.00
     * }
     * 
     * Response:
     * {
     *   "id": "uuid",
     *   "status": "PENDING",
     *   "fromAmount": 1000.00,
     *   "toAmount": 83250.00,
     *   "exchangeRate": 83.25
     * }
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(@RequestBody PaymentRequest request) {
        log.info("POST /api/payments - Initiating payment");
        
        paymentsInitiated.increment();
        
        try {
            Payment payment = paymentService.initiatePayment(request);
            return ResponseEntity.ok(PaymentResponse.fromPayment(payment));
        } catch (Exception e) {
            log.error("Payment initiation failed: {}", e.getMessage(), e);
            paymentsFailed.increment();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Executes complete payment flow.
     * 
     * POST /api/payments/execute
     * 
     * This endpoint demonstrates the full payment lifecycle:
     * 1. Initiate payment
     * 2. Process stablecoin transaction
     * 3. Confirm blockchain transaction
     * 4. Settle to local currency
     */
    @PostMapping("/execute")
    public ResponseEntity<PaymentResponse> executePayment(@RequestBody PaymentRequest request) {
        log.info("POST /api/payments/execute - Executing complete payment flow");
        
        paymentsInitiated.increment();
        
        return paymentDuration.record(() -> {
            try {
                Payment payment = paymentService.executePayment(request);
                
                if (payment.status() == com.shor.payment.domain.PaymentStatus.SETTLED) {
                    paymentsSucceeded.increment();
                } else {
                    paymentsFailed.increment();
                }
                
                return ResponseEntity.ok(PaymentResponse.fromPayment(payment));
            } catch (Exception e) {
                log.error("Payment execution failed: {}", e.getMessage(), e);
                paymentsFailed.increment();
                return ResponseEntity.internalServerError().build();
            }
        });
    }
    
    /**
     * Gets payment status.
     * 
     * GET /api/payments/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable UUID id) {
        log.info("GET /api/payments/{} - Retrieving payment", id);
        
        return paymentService.findByPaymentId(id)
            .map(PaymentResponse::fromPayment)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Health check endpoint.
     * 
     * GET /api/payments/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Shor Payment Engine is running");
    }
}
