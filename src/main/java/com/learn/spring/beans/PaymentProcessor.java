package com.learn.spring.beans;

/*
 * EXERCISE 3 — @Primary and @Qualifier
 * =====================================================================
 * This interface is COMPLETE. Do not modify.
 *
 * It's the contract both PaypalPaymentProcessor and StripePaymentProcessor
 * will implement, so Spring will see TWO beans of type PaymentProcessor.
 * That's the situation @Primary / @Qualifier exists to resolve.
 * =====================================================================
 */
public interface PaymentProcessor {
    String charge(int cents);
}
