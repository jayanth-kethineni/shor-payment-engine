## Shor Interview Prep Guide

**Goal:** Ace the interview and get the offer.

**Strategy:**
1.  **Know their problem** better than they do.
2.  **Frame your experience** in the context of their challenges.
3.  **Demonstrate production thinking**, not just academic knowledge.

---

### Your Story (The 30-Second Pitch)

> "I'm a backend engineer passionate about building high-performance, reliable payment systems. At CRED, I worked on a system that processed over 1,000 transactions per second with sub-50ms latency. I was so inspired by Shor's mission that I built a production-grade stablecoin settlement engine to demonstrate how I can help you solve your core technical challenges around idempotency, multi-currency support, and compliance. I'm excited to help you build the future of global payroll."

---

### Key Technical Topics to Master

#### 1. Stablecoin & Blockchain

**Q: How would you ensure a stablecoin payment is confirmed before marking it as 'paid'?**

**A:** "I'd monitor the blockchain in real-time. For Polygon, I'd wait for about 30 seconds of block confirmations to ensure finality. For Ethereum, about 2 minutes. The system would show a 'pending' status to the user immediately, then transition to 'confirmed' only after finality is reached. This prevents us from marking a payment as complete before it's irreversible."

**Q: What are the trade-offs between using Polygon vs. Ethereum for payments?**

**A:** "Polygon is faster and cheaper, making it ideal for smaller, frequent payments where speed is critical. Ethereum is more decentralized and secure, making it better for high-value transactions where security outweighs cost. My engine uses an intelligent routing strategy: Polygon for payments under $10,000, and Ethereum for anything above."

#### 2. Idempotency

**Q: What happens if a user clicks 'Pay' twice? How do you prevent double-payment?**

**A:** "I use idempotency keys. The client generates a unique UUID for each payment request. Before processing, the server checks if this UUID exists in our audit log. If it does, we return the existing result without reprocessing. If not, we process the payment and store the UUID with the result. This is a standard pattern used by Stripe and other major payment processors, and it guarantees that retries are safe."

#### 3. System Design

**Q: How would you design a system to process 10,000 payments simultaneously?**

**A:** "I'd use an event-driven architecture with Kafka. The API would receive payment requests, publish them to a Kafka topic, and return a 'pending' status immediately. A fleet of workers would consume from the topic in parallel, process the payments, and publish result events. This decouples the API from the payment processing, allowing us to scale the workers independently to handle any load."

**Q: What happens if your stablecoin provider's API goes down?**

**A:** "My system uses a circuit breaker pattern with Resilience4j. After a few consecutive failures, the circuit opens, and we stop calling the failing provider. We then automatically fall back to a secondary provider (e.g., from Circle to Tether). If all providers are down, we queue the payments for later retry and notify the user of the delay. This prevents a single provider outage from taking down our entire system."

#### 4. Multi-Currency & Exchange Rates

**Q: How do you handle exchange rate volatility during a payment?**

**A:** "I lock the exchange rate at the beginning of the payment process. When the user initiates a payment, we fetch the current rate and cache it in Redis with a 10-minute TTL, associated with the payment ID. This locked rate is used for the entire lifecycle of that transaction, ensuring the user gets the exact amount they were quoted, regardless of market fluctuations."

---

### Questions to Ask Them

Asking smart questions shows you're thinking like a partner, not just an employee.

1.  **"What is your current stack for payment processing? Are you using a third-party service like Circle's API, or are you interacting directly with the blockchain?"** (Shows you understand the technical landscape.)

2.  **"What has been your biggest technical challenge so far in building out the payment infrastructure?"** (Shows you want to solve their real problems.)

3.  **"How are you currently handling compliance and audit trails for cross-border payments?"** (Shows you're thinking about the business and regulatory aspects.)

4.  **"What is your vision for the engineering culture at Shor? What kind of engineer thrives on your team?"** (Shows you care about team fit.)

---

### Final Checklist Before the Interview

*   [ ] **Review your project code.** Be able to explain every line.
*   [ ] **Practice your 30-second pitch.**
*   [ ] **Read Shor's YC launch page again.** Know their mission inside and out.
*   [ ] **Research Daivik and Avi's backgrounds.** Find common ground.
*   [ ] **Prepare your questions for them.**

**You are ready. You have done the work. Be confident.**
