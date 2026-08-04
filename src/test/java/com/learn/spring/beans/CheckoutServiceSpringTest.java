package com.learn.spring.beans;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;

/*
 * TEST 3B — Spring test for @Primary and @Qualifier resolution
 * =====================================================================
 *
 * GOAL
 *   Verify that Spring resolved BOTH PaymentProcessor injections
 *   correctly:
 *     - The unqualified one got the @Primary bean (Paypal).
 *     - The @Qualifier-tagged one got Stripe.
 *
 * WHAT TO TYPE
 *   1. Class-level: @SpringJUnitConfig(MultipleBeansApp.class)
 *
 *   2. Three @Autowired fields (we'll grab them straight from the context
 *      and check their types):
 *
 *        @Autowired
 *        PaymentProcessor defaultProcessor;       // gets @Primary by default
 *
 *        @Autowired
 *        @Qualifier("stripePaymentProcessor")
 *        PaymentProcessor explicitProcessor;
 *
 *        @Autowired
 *        CheckoutService service;
 *      Imports:
 *        import org.springframework.beans.factory.annotation.Autowired;
 *        import org.springframework.beans.factory.annotation.Qualifier;
 *
 *   3. Two @Test methods:
 *
 *        @Test
 *        void primaryResolvesToPaypal() {
 *            assertThat(defaultProcessor).isInstanceOf(PaypalPaymentProcessor.class);
 *        }
 *
 *        @Test
 *        void qualifierResolvesToStripe() {
 *            assertThat(explicitProcessor).isInstanceOf(StripePaymentProcessor.class);
 *        }
 *
 *      Bonus 3rd test — verify CheckoutService's behavior end-to-end:
 *
 *        @Test
 *        void checkoutServiceUsesCorrectProcessors() {
 *            // The actual implementations return real strings — call runDemo
 *            // and verify it doesn't throw. (Capturing stdout is awkward; this
 *            // is mostly a smoke test of the wiring.)
 *            service.runDemo();
 *        }
 *
 * WHY THIS MATTERS
 *   - This is the test that catches @Primary / @Qualifier mistakes.
 *   - The Mockito test passes regardless of @Primary; only Spring sees
 *     the wiring.
 *
 * BREAK IT
 *   - Remove @Primary from PaypalPaymentProcessor → Spring throws
 *     NoUniqueBeanDefinitionException at startup. The test never runs.
 *   - Change the @Qualifier value to a typo → NoSuchBeanDefinitionException.
 * =====================================================================
 */
@SpringJUnitConfig(MultipleBeansApp.class)
class CheckoutServiceSpringTest {

    // TODO:
    //   1. @SpringJUnitConfig(MultipleBeansApp.class) at class level.
    //   2. Three @Autowired fields (one needs @Qualifier).
    //   3. Two or three @Test methods asserting the correct types.

    @Autowired
    PaymentProcessor paypalPaymentProcessor;
    @Autowired
    PaymentProcessor stripePaymentProcessor;

    @Test
    void testNotNull(){
        assertThat(stripePaymentProcessor).isNotNull().isInstanceOf(PaymentProcessor.class);
        assertThat(paypalPaymentProcessor).isNotNull().isInstanceOf(PaymentProcessor.class);
        assertThat(paypalPaymentProcessor).isNotNull().isInstanceOf(PaypalPaymentProcessor.class);
        assertThat(stripePaymentProcessor).isNotNull().isInstanceOf(StripePaymentProcessor.class);
    }

}
