package com.learn.spring.beans;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/*
 * EXERCISE 3 — @Primary and @Qualifier
 * =====================================================================
 *
 * GOAL
 *   Inject TWO PaymentProcessor instances:
 *     - The DEFAULT one (Spring picks the @Primary).
 *     - The EXPLICIT one (use @Qualifier to reach the non-primary).
 *
 * WHAT TO TYPE
 *   1. Add @Component above the class.
 *      Imports:
 *        import org.springframework.stereotype.Component;
 *        import org.springframework.beans.factory.annotation.Qualifier;
 *
 *   2. Add two final fields:
 *        private final PaymentProcessor defaultProcessor;
 *        private final PaymentProcessor explicitProcessor;
 *
 *   3. Add a constructor that takes both, with the SECOND parameter
 *      annotated with @Qualifier("stripePaymentProcessor"):
 *
 *        public CheckoutService(
 *                PaymentProcessor defaultProcessor,
 *                @Qualifier("stripePaymentProcessor") PaymentProcessor explicitProcessor) {
 *            this.defaultProcessor  = defaultProcessor;
 *            this.explicitProcessor = explicitProcessor;
 *        }
 *
 *   4. Implement runDemo() to print TWO lines:
 *        System.out.println("default:  " + defaultProcessor.charge(100));
 *        System.out.println("explicit: " + explicitProcessor.charge(200));
 *
 * VERIFY
 *   Run MultipleBeansApp. Expected output:
 *     default:  [paypal] charged 100 cents
 *     explicit: [stripe] charged 200 cents
 *
 * BREAK IT
 *   - Change the @Qualifier value to a typo, e.g. @Qualifier("stripe") →
 *     NoSuchBeanDefinitionException at startup. The qualifier name must
 *     match the bean name exactly.
 * =====================================================================
 */
@Component
public class CheckoutService {


    private final PaymentProcessor paypalPaymentProcessor;
    private final PaymentProcessor stripePaymentProcessor;

    public CheckoutService(PaymentProcessor paypalPaymentProcessor,PaymentProcessor stripePaymentProcessor){
        this.paypalPaymentProcessor  = paypalPaymentProcessor;
        this.stripePaymentProcessor = stripePaymentProcessor;
    }




    public void runDemo() {

        // TODO: print "default: ..." and "explicit: ..." using the two injected processors
        System.out.println("default:  " + paypalPaymentProcessor.charge(100));
        System.out.println("explicit: " + stripePaymentProcessor.charge(200));
    }
}
