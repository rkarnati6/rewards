package com.learn.spring.ioc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/*
 * TEST 1B — Spring context test for Greeter
 * =====================================================================
 *
 * GOAL
 *   Verify that Greeter is registered as a Spring bean and can be
 *   autowired from an ApplicationContext. This validates WIRING, not
 *   just LOGIC.
 *
 * WHAT TO TYPE
 *   1. Class-level annotation:
 *        @SpringJUnitConfig(HelloIocApp.class)
 *      Import:
 *        import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
 *
 *      What this does: tells Spring Test to bootstrap a context using
 *      HelloIocApp as the configuration source. The component scan
 *      runs, beans are registered, and dependencies are injected into
 *      this test class.
 *
 *   2. Add an @Autowired field for the bean:
 *        @Autowired
 *        Greeter greeter;
 *      Import:
 *        import org.springframework.beans.factory.annotation.Autowired;
 *
 *   3. Add ONE @Test method:
 *
 *        @Test
 *        void greeter_isWiredFromContext() {
 *            assertThat(greeter).isNotNull();
 *            assertThat(greeter.hello()).isEqualTo("Hello from Spring!");
 *        }
 *
 * WHY THIS MATTERS
 *   - If @Component is missing from Greeter, the TEST FAILS AT STARTUP
 *     with NoSuchBeanDefinitionException — before your assertions run.
 *   - That's the test catching a wiring bug, not a logic bug.
 *   - Both tests (unit + Spring) catch different classes of mistake.
 *     Run both.
 *
 * BREAK IT
 *   - Comment out @Component on Greeter, run this test.
 *     → Test fails at injection time. Note the error happens BEFORE
 *       any test method runs. That's Spring saying "wiring is broken."
 * =====================================================================
 */
@SpringJUnitConfig(HelloIocApp.class)
class GreeterSpringTest {

    // TODO: add @SpringJUnitConfig at the class level,
    //       an @Autowired Greeter field, and a @Test method

    @Autowired
    Greeter greeter;

    @Test
    void greeter_isWiredFromContext(){
        assertNotNull(greeter);
        assertEquals("Hello from spring", greeter.hello());
    }
}
