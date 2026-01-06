package com.shor.payment.engine;

/**
 * Stablecoin provider options.
 * 
 * Each provider has different characteristics:
 * - USDC_POLYGON: Fast (30s), cheap ($0.01), less decentralized
 * - USDC_ETHEREUM: Slower (2min), expensive ($1.00), more decentralized
 * - USDT_ETHEREUM: Similar to USDC_ETHEREUM, fallback option
 */
public enum StablecoinProvider {
    /**
     * USDC on Polygon network.
     * - Confirmation time: ~30 seconds
     * - Gas fee: ~$0.01
     * - Best for: Small to medium payments (<$10K)
     */
    USDC_POLYGON("USDC", "Polygon", 30, 0.01),
    
    /**
     * USDC on Ethereum mainnet.
     * - Confirmation time: ~2 minutes
     * - Gas fee: ~$1.00
     * - Best for: Large payments (>$10K)
     */
    USDC_ETHEREUM("USDC", "Ethereum", 120, 1.00),
    
    /**
     * USDT on Ethereum mainnet.
     * - Confirmation time: ~2 minutes
     * - Gas fee: ~$1.00
     * - Best for: Fallback when USDC unavailable
     */
    USDT_ETHEREUM("USDT", "Ethereum", 120, 1.00);
    
    private final String stablecoin;
    private final String network;
    private final int confirmationTimeSeconds;
    private final double gasFeeUsd;
    
    StablecoinProvider(String stablecoin, String network, int confirmationTimeSeconds, double gasFeeUsd) {
        this.stablecoin = stablecoin;
        this.network = network;
        this.confirmationTimeSeconds = confirmationTimeSeconds;
        this.gasFeeUsd = gasFeeUsd;
    }
    
    public String getStablecoin() {
        return stablecoin;
    }
    
    public String getNetwork() {
        return network;
    }
    
    public int getConfirmationTimeSeconds() {
        return confirmationTimeSeconds;
    }
    
    public double getGasFeeUsd() {
        return gasFeeUsd;
    }
    
    /**
     * Selects optimal provider based on payment amount.
     * 
     * Logic:
     * - Small payments (<$10K): Use Polygon for speed and low cost
     * - Large payments (>=$10K): Use Ethereum for security
     */
    public static StablecoinProvider selectOptimal(double amountUsd) {
        if (amountUsd >= 10000) {
            return USDC_ETHEREUM;
        }
        return USDC_POLYGON;
    }
}
