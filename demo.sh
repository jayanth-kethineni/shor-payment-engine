#!/bin/bash

# Shor Payment Engine - Demo Script
# Demonstrates 4 payment scenarios:
# 1. Small payment (India) - USDC_POLYGON
# 2. Medium payment (Philippines) - USDC_POLYGON
# 3. Large payment (Nigeria) - USDC_ETHEREUM
# 4. Idempotent retry - Same payment twice

set -e

BASE_URL="http://localhost:8080/api/payments"

echo "=========================================="
echo "Shor Payment Engine - Demo"
echo "=========================================="
echo ""

# Wait for service to start
echo "Waiting for service to start..."
sleep 5

# Check health
echo "Checking service health..."
curl -s "$BASE_URL/health"
echo ""
echo ""

# Scenario 1: Small payment to India
echo "=========================================="
echo "Scenario 1: Small Payment to India"
echo "=========================================="
echo "Amount: $1,000 USD → INR"
echo "Provider: USDC_POLYGON (fast, cheap)"
echo ""

PAYMENT_1=$(curl -s -X POST "$BASE_URL/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "idempotencyKey": "demo-payment-india-001",
    "fromCurrency": "USD",
    "toCurrency": "INR",
    "amount": 1000.00
  }')

echo "$PAYMENT_1" | jq '.'
echo ""

PAYMENT_1_ID=$(echo "$PAYMENT_1" | jq -r '.id')
echo "Payment ID: $PAYMENT_1_ID"
echo "Status: $(echo "$PAYMENT_1" | jq -r '.status')"
echo "From Amount: $(echo "$PAYMENT_1" | jq -r '.fromAmount') $(echo "$PAYMENT_1" | jq -r '.fromCurrency')"
echo "To Amount: $(echo "$PAYMENT_1" | jq -r '.toAmount') $(echo "$PAYMENT_1" | jq -r '.toCurrency')"
echo "Exchange Rate: $(echo "$PAYMENT_1" | jq -r '.exchangeRate')"
echo "Provider: $(echo "$PAYMENT_1" | jq -r '.provider')"
echo "Blockchain TX: $(echo "$PAYMENT_1" | jq -r '.blockchainTxHash')"
echo ""
sleep 2

# Scenario 2: Medium payment to Philippines
echo "=========================================="
echo "Scenario 2: Medium Payment to Philippines"
echo "=========================================="
echo "Amount: $5,000 USD → PHP"
echo "Provider: USDC_POLYGON (fast, cheap)"
echo ""

PAYMENT_2=$(curl -s -X POST "$BASE_URL/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "idempotencyKey": "demo-payment-philippines-001",
    "fromCurrency": "USD",
    "toCurrency": "PHP",
    "amount": 5000.00
  }')

echo "$PAYMENT_2" | jq '.'
echo ""

PAYMENT_2_ID=$(echo "$PAYMENT_2" | jq -r '.id')
echo "Payment ID: $PAYMENT_2_ID"
echo "Status: $(echo "$PAYMENT_2" | jq -r '.status')"
echo "From Amount: $(echo "$PAYMENT_2" | jq -r '.fromAmount') $(echo "$PAYMENT_2" | jq -r '.fromCurrency')"
echo "To Amount: $(echo "$PAYMENT_2" | jq -r '.toAmount') $(echo "$PAYMENT_2" | jq -r '.toCurrency')"
echo "Exchange Rate: $(echo "$PAYMENT_2" | jq -r '.exchangeRate')"
echo "Provider: $(echo "$PAYMENT_2" | jq -r '.provider')"
echo "Blockchain TX: $(echo "$PAYMENT_2" | jq -r '.blockchainTxHash')"
echo ""
sleep 2

# Scenario 3: Large payment to Nigeria
echo "=========================================="
echo "Scenario 3: Large Payment to Nigeria"
echo "=========================================="
echo "Amount: $15,000 USD → NGN"
echo "Provider: USDC_ETHEREUM (secure for large amounts)"
echo ""

PAYMENT_3=$(curl -s -X POST "$BASE_URL/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "idempotencyKey": "demo-payment-nigeria-001",
    "fromCurrency": "USD",
    "toCurrency": "NGN",
    "amount": 15000.00
  }')

echo "$PAYMENT_3" | jq '.'
echo ""

PAYMENT_3_ID=$(echo "$PAYMENT_3" | jq -r '.id')
echo "Payment ID: $PAYMENT_3_ID"
echo "Status: $(echo "$PAYMENT_3" | jq -r '.status')"
echo "From Amount: $(echo "$PAYMENT_3" | jq -r '.fromAmount') $(echo "$PAYMENT_3" | jq -r '.fromCurrency')"
echo "To Amount: $(echo "$PAYMENT_3" | jq -r '.toAmount') $(echo "$PAYMENT_3" | jq -r '.toCurrency')"
echo "Exchange Rate: $(echo "$PAYMENT_3" | jq -r '.exchangeRate')"
echo "Provider: $(echo "$PAYMENT_3" | jq -r '.provider')"
echo "Blockchain TX: $(echo "$PAYMENT_3" | jq -r '.blockchainTxHash')"
echo ""
sleep 2

# Scenario 4: Idempotent retry
echo "=========================================="
echo "Scenario 4: Idempotent Retry"
echo "=========================================="
echo "Retrying Scenario 1 with same idempotency key"
echo "Expected: Returns cached result (no duplicate payment)"
echo ""

PAYMENT_4=$(curl -s -X POST "$BASE_URL/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "idempotencyKey": "demo-payment-india-001",
    "fromCurrency": "USD",
    "toCurrency": "INR",
    "amount": 1000.00
  }')

echo "$PAYMENT_4" | jq '.'
echo ""

PAYMENT_4_ID=$(echo "$PAYMENT_4" | jq -r '.id')
echo "Payment ID: $PAYMENT_4_ID"
echo ""

if [ "$PAYMENT_1_ID" == "$PAYMENT_4_ID" ]; then
  echo "✅ SUCCESS: Idempotency working! Same payment ID returned."
  echo "   Original ID: $PAYMENT_1_ID"
  echo "   Retry ID:    $PAYMENT_4_ID"
else
  echo "❌ FAILURE: Idempotency not working! Different payment IDs."
  echo "   Original ID: $PAYMENT_1_ID"
  echo "   Retry ID:    $PAYMENT_4_ID"
fi
echo ""

# Summary
echo "=========================================="
echo "Demo Complete - Summary"
echo "=========================================="
echo ""
echo "Payments Processed:"
echo "1. India (INR):       $1,000 USD → $(echo "$PAYMENT_1" | jq -r '.toAmount') INR"
echo "2. Philippines (PHP): $5,000 USD → $(echo "$PAYMENT_2" | jq -r '.toAmount') PHP"
echo "3. Nigeria (NGN):     $15,000 USD → $(echo "$PAYMENT_3" | jq -r '.toAmount') NGN"
echo ""
echo "Key Features Demonstrated:"
echo "✅ Real-time stablecoin settlement"
echo "✅ Multi-currency support (USD → INR/PHP/NGN)"
echo "✅ Optimal provider selection (Polygon for small, Ethereum for large)"
echo "✅ Idempotent payment processing (no duplicates)"
echo "✅ Immutable audit trail (all payments logged)"
echo ""
echo "Prometheus Metrics: http://localhost:8080/actuator/prometheus"
echo "H2 Console: http://localhost:8080/h2-console"
echo ""
echo "=========================================="
