package com.learn.spring.boot.properties;

/*
 * TEST 7 — Spring test for @ConfigurationProperties binding
 * =====================================================================
 *
 * GOAL
 *   Verify that Spring loaded email.properties and bound the values
 *   to EmailSettings correctly.
 *
 * WHAT TO TYPE
 *   1. Class-level: @SpringJUnitConfig(PropertiesApp.class)
 *
 *   2. @Autowired field:
 *        @Autowired
 *        EmailSettings settings;
 *
 *   3. Test method:
 *
 *        @Test
 *        void emailSettings_arePopulatedFromPropertiesFile() {
 *            assertThat(settings.host()).isEqualTo("smtp.example.com");
 *            assertThat(settings.port()).isEqualTo(587);
 *            assertThat(settings.from()).isEqualTo("noreply@example.com");
 *        }
 *
 *   BONUS — verify EmailNotifier sees the same data via @Value:
 *
 *        @Autowired
 *        EmailNotifier notifier;
 *
 *        @Test
 *        void emailNotifier_isInjectedAndCanRun() {
 *            assertThat(notifier).isNotNull();
 *            notifier.printSummary();   // smoke check, no exception
 *        }
 *
 * IMPORTS YOU'LL NEED
 *   import org.junit.jupiter.api.Test;
 *   import org.springframework.beans.factory.annotation.Autowired;
 *   import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
 *   import static org.assertj.core.api.Assertions.assertThat;
 *
 * BREAK IT
 *   - Change email.properties value: email.port=abc → startup fails
 *     with a Spring binding error before the test runs.
 *   - Remove @ConfigurationProperties from EmailSettings → injection
 *     fails (no bean) at startup. Read the message.
 * =====================================================================
 */
class EmailSettingsSpringTest {

    // TODO: @SpringJUnitConfig(PropertiesApp.class), @Autowired EmailSettings,
    //       and the @Test method that asserts the three property values.
}
