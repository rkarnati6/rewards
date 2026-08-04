package com.learn.spring.beans;

import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/*
 * EXERCISE 3 — @Primary and @Qualifier
 * =====================================================================
 *
 * GOAL
 *   Mark this as the DEFAULT PaymentProcessor implementation.
 *
 * WHAT TO TYPE
 *   1. Add two annotations above the class:
 *        @Component
 *        @Primary
 *      Imports:
 *        import org.springframework.stereotype.Component;
 *        import org.springframework.context.annotation.Primary;
 *
 *   2. Implement charge(int cents) to return:
 *        "[paypal] charged " + cents + " cents"
 *
 * WHY @Primary
 *   When two beans implement the same interface, Spring can't choose
 *   automatically. @Primary marks one as "the default if no qualifier".
 *
 * BREAK IT
 *   - Remove @Primary, leave both processors as plain @Component →
 *     NoUniqueBeanDefinitionException at startup. Read the message.
 * =====================================================================
 */
@Component
@Lazy
@Primary
public class PaypalPaymentProcessor implements PaymentProcessor {

    @Override
    public String charge(int cents) {
        // TODO: return the formatted [paypal] message
        return "[paypal] charged " + cents + " cents";
    }
}
