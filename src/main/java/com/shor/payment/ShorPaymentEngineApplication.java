package com.shor.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Shor Payment Engine - Stablecoin Settlement System
 * 
 * A production-grade payment settlement engine demonstrating:
 * - Real-time stablecoin payment processing
 * - Idempotent payment handling
 * - Multi-currency support
 * - Compliance audit trails
 * - Circuit breaker patterns for resilience
 * 
 * Built for Shor (YC S25) - Global Payroll Platform
 * 
 * @author Jayanth Kethineni
 */
@SpringBootApplication
@EnableCaching
@EnableJpaAuditing
public class ShorPaymentEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShorPaymentEngineApplication.class, args);
    }
}
