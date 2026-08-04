package com.learn.spring.beans;

import org.springframework.stereotype.Component;

/*
 * EXERCISE 3 — @Primary and @Qualifier
 * =====================================================================
 *
 * GOAL
 *   The non-primary alternative. Reachable only by name (qualifier).
 *
 * WHAT TO TYPE
 *   1. Add @Component (NOT @Primary) above the class.
 *      Import: import org.springframework.stereotype.Component;
 *
 *   2. Implement charge(int cents) to return:
 *        "[stripe] charged " + cents + " cents"
 *
 * BEAN NAME
 *   Spring derives the bean name from the class name with the first
 *   letter lowercased: StripePaymentProcessor → "stripePaymentProcessor".
 *   That's the string you use in @Qualifier(...) to reach it.
 * =====================================================================
 */
@Component
public class StripePaymentProcessor implements PaymentProcessor {

    @Override
    public String charge(int cents) {
        // TODO: return the formatted [stripe] message
        return "[stripe] charged " + cents + " cents";
    }
}
