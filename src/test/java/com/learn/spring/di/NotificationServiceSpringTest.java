package com.learn.spring.di;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;

/*
 * TEST 2B — Spring context test for NotificationService
 * =====================================================================
 *
 * GOAL
 *   Verify the FULL wiring: Spring discovers both beans, builds them,
 *   constructor-injects Notifier into NotificationService, and the
 *   end-to-end call works.
 *
 * WHAT TO TYPE
 *   1. Class-level annotation:
 *        @SpringJUnitConfig(ConstructorDiApp.class)
 *      Import: import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
 *
 *   2. @Autowired field:
 *        @Autowired
 *        NotificationService service;
 *
 *   3. ONE @Test method:
 *
 *        @Test
 *        void serviceIsWired_andCanBeInvoked() {
 *            assertThat(service).isNotNull();
 *            // Calling it shouldn't throw — both beans are real.
 *            service.notifyUser("smoke");
 *        }
 *
 *   This test doesn't VERIFY behavior the way Mockito does (we'd need
 *   to capture stdout for that, which is awkward). It's an INTEGRATION
 *   smoke test: "does it boot and run end-to-end?"
 *
 * WHY THIS MATTERS
 *   - Catches wiring bugs Mockito tests can't see (missing @Component,
 *     wrong @Qualifier, broken @Configuration).
 *   - In real projects you'd write Mockito tests for behavior coverage
 *     and a smaller number of Spring tests for integration coverage.
 *
 * BREAK IT
 *   - Comment out @Component on Notifier or NotificationService.
 *     → Spring fails at startup. The Mockito test in the same package
 *       still passes (it doesn't care about Spring wiring).
 * =====================================================================
 */
@SpringJUnitConfig(ConstructorDiApp.class)
class NotificationServiceSpringTest {

    // TODO: @SpringJUnitConfig(ConstructorDiApp.class) at class level,
    //       @Autowired NotificationService field, one @Test method.

    @Autowired
    NotificationService service;

    @Test
    void testBeanContext(){
        assertThat(service).isNotNull();
        service.notifyUser("smoke");
    }

}
