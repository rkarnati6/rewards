package com.learn.spring.boot.conditional;

/*
 * TEST 9 — Spring test for @ConditionalOnProperty
 * =====================================================================
 *
 * GOAL
 *   Verify that toggling the "feature.new" property changes which
 *   RequestHandler bean Spring registers. This is the SAME mechanism
 *   that Spring Boot's auto-configuration uses to decide whether to
 *   wire up DataSource, Kafka, Mongo, etc.
 *
 * WHAT TO TYPE
 *
 *   This requires a programmatic context build because @ActiveProfiles
 *   doesn't help here — we need to set a PROPERTY (not a profile) before
 *   refresh.
 *
 *   1. Two test methods, each builds its own context:
 *
 *        @Test
 *        void newHandler_isRegisteredWhenFeatureNewIsTrue() {
 *            try (var ctx = new AnnotationConfigApplicationContext()) {
 *                System.setProperty("feature.new", "true");
 *                ctx.register(ConditionalApp.class);
 *                ctx.refresh();
 *
 *                RequestHandler h = ctx.getBean(RequestHandler.class);
 *                assertThat(h).isInstanceOf(NewHandler.class);
 *                assertThat(h.handle())
 *                    .isEqualTo("[NewHandler] handling request the new way");
 *            } finally {
 *                System.clearProperty("feature.new");
 *            }
 *        }
 *
 *        @Test
 *        void legacyHandler_isRegisteredWhenFeatureNewIsAbsent() {
 *            System.clearProperty("feature.new");   // ensure clean state
 *            try (var ctx = new AnnotationConfigApplicationContext()) {
 *                ctx.register(ConditionalApp.class);
 *                ctx.refresh();
 *
 *                RequestHandler h = ctx.getBean(RequestHandler.class);
 *                assertThat(h).isInstanceOf(LegacyHandler.class);
 *            }
 *        }
 *
 * IMPORTANT
 *   Always clear the system property in a finally block (or @AfterEach).
 *   System properties leak across tests and you'll get bewildering
 *   failures otherwise. Test isolation matters.
 *
 * IMPORTS
 *   import org.junit.jupiter.api.Test;
 *   import org.springframework.context.annotation.AnnotationConfigApplicationContext;
 *   import static org.assertj.core.api.Assertions.assertThat;
 *
 * BREAK IT
 *   - Forget the finally block → second test inherits feature.new=true
 *     from the first → fails. This is why state hygiene matters.
 *   - Remove matchIfMissing=true from LegacyHandler →
 *     legacyHandler_isRegisteredWhenFeatureNewIsAbsent() fails because
 *     no bean is registered.
 * =====================================================================
 */
class ConditionalSpringTest {

    // TODO: write the two @Test methods, each constructing its own
    //       AnnotationConfigApplicationContext after setting/clearing
    //       the system property.
}
