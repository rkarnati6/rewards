package com.learn.spring.beans;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

/*
 * TEST 3A — Mockito test for CheckoutService with two collaborators
 * =====================================================================
 *
 * GOAL
 *   Practice mocking MULTIPLE dependencies of the same type. Spring's
 *   @Primary / @Qualifier are not relevant here — we wire the mocks in
 *   manually via the constructor.
 *
 * WHAT TO TYPE
 *   1. Class-level: @ExtendWith(MockitoExtension.class)
 *
 *   2. Three fields:
 *        @Mock
 *        PaymentProcessor defaultProcessor;
 *
 *        @Mock
 *        PaymentProcessor explicitProcessor;
 *
 *        CheckoutService service;
 *
 *      Note: do NOT use @InjectMocks here. We want to construct
 *      service manually so we control exactly which mock goes where.
 *
 *   3. A @BeforeEach that builds the service:
 *
 *        @BeforeEach
 *        void setUp() {
 *            service = new CheckoutService(defaultProcessor, explicitProcessor);
 *            // (assumes you'll have stored both via constructor in the exercise)
 *        }
 *      Import: import org.junit.jupiter.api.BeforeEach;
 *
 *      ALTERNATIVE: if your CheckoutService stores them as fields without
 *      a public ctor, use @InjectMocks and let Mockito wire them. But
 *      Mockito won't know which mock matches which constructor parameter
 *      when both are the same type — manual construction is safer.
 *
 *   4. A @Test method:
 *
 *        @Test
 *        void runDemo_invokesBothProcessors() {
 *            when(defaultProcessor.charge(100)).thenReturn("[mock-default] 100");
 *            when(explicitProcessor.charge(200)).thenReturn("[mock-explicit] 200");
 *
 *            service.runDemo();
 *
 *            verify(defaultProcessor).charge(100);
 *            verify(explicitProcessor).charge(200);
 *        }
 *      Imports:
 *        import static org.mockito.Mockito.when;
 *        import static org.mockito.Mockito.verify;
 *
 * WHY THIS MATTERS
 *   - Demonstrates `when(...).thenReturn(...)` for stubbing return values.
 *   - Demonstrates `verify(...)` for asserting interactions.
 *   - Multiple mocks of the SAME type require manual wiring or
 *     careful @InjectMocks usage.
 *
 * BREAK IT
 *   - Remove the explicit charge call from runDemo() → the second
 *     verify() fails: "wanted but not invoked".
 *   - Swap the args in runDemo (default with 200, explicit with 100) →
 *     verify fails because the captured args don't match.
 * =====================================================================
 */
@ExtendWith(MockitoExtension.class)
class CheckoutServiceMockitoTest {

    // TODO:
    //   1. Add @ExtendWith(MockitoExtension.class) at class level.
    //   2. Add two @Mock fields and one CheckoutService field.
    //   3. @BeforeEach to construct the service with both mocks.
    //   4. @Test method that stubs charges, calls runDemo(), and verifies.

    @Mock
    PaymentProcessor paypalPaymentProcessor;
    @Mock
    PaymentProcessor stripePaymentProcessor;

    @InjectMocks
    CheckoutService checkoutService;

    @Test
    void test(){

        assertThat(paypalPaymentProcessor).isNotNull().isInstanceOf(PaymentProcessor.class);
        assertThat(stripePaymentProcessor).isNotNull().isInstanceOf(PaymentProcessor.class);
        checkoutService.runDemo();
        verify(paypalPaymentProcessor).charge(eq(100));


    }
}
