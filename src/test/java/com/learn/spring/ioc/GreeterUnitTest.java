package com.learn.spring.ioc;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/*
 * TEST 1A — Pure unit test for Greeter
 * =====================================================================
 *
 * GOAL
 *   Verify Greeter.hello() returns the right string. No Spring, no
 *   Mockito — just JUnit + AssertJ. The simplest, fastest kind of test.
 *
 * WHAT TO TYPE
 *   1. Write ONE test method:
 *
 *      @Test
 *      void hello_returnsExpectedGreeting() {
 *          Greeter greeter = new Greeter();   // no Spring; just `new`
 *          assertThat(greeter.hello()).isEqualTo("Hello from Spring!");
 *      }
 *
 *   2. Imports needed (IDE will auto-import):
 *        import org.junit.jupiter.api.Test;
 *        import static org.assertj.core.api.Assertions.assertThat;
 *
 * WHY THIS MATTERS
 *   - This test runs in ~5 ms. No Spring context to bootstrap.
 *   - The class has no dependencies, so we don't need DI here.
 *   - The test pyramid says: have many of these, fewer Spring tests.
 *
 * VERIFY
 *   Run the test. It will FAIL until you implement Greeter.hello().
 *   Once Greeter returns "Hello from Spring!", the test passes — green.
 *
 * BREAK IT
 *   - Change the assertion to a different string → test fails. Read the
 *     AssertJ message: it shows expected vs actual side-by-side.
 * =====================================================================
 */
class GreeterUnitTest {

    // TODO: write the @Test method
    @Test
    void testBeanMessage(){
        Greeter greeter = new Greeter();
        assertThat(greeter.hello()).isEqualTo("Hello from spring");
    }
}
