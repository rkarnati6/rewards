package com.learn.spring.boot.profiles;

/*
 * TEST 8 — Spring test for @Profile
 * =====================================================================
 *
 * GOAL
 *   Verify the right Greeting bean is registered based on @ActiveProfiles.
 *
 *   We need TWO test classes (or use nested classes) because @ActiveProfiles
 *   is a class-level annotation — different profiles need different test
 *   classes. Below we use nested classes for compactness.
 *
 * WHAT TO TYPE
 *
 *   Option A — Two top-level test classes (simpler, more typing):
 *
 *      Class 1 — class ProfilesDevTest:
 *        @SpringJUnitConfig(ProfilesApp.class)
 *        @ActiveProfiles("dev")
 *        class ProfilesDevTest {
 *            @Autowired Greeting greeting;
 *            @Test void devGreeting_isRegistered() {
 *                assertThat(greeting).isInstanceOf(DevGreeting.class);
 *                assertThat(greeting.message()).isEqualTo("Hello from DEV environment!");
 *            }
 *        }
 *
 *      Class 2 — class ProfilesProdTest:
 *        @SpringJUnitConfig(ProfilesApp.class)
 *        @ActiveProfiles("prod")
 *        class ProfilesProdTest {
 *            @Autowired Greeting greeting;
 *            @Test void prodGreeting_isRegistered() {
 *                assertThat(greeting).isInstanceOf(ProdGreeting.class);
 *                assertThat(greeting.message()).isEqualTo("Hello from PROD environment!");
 *            }
 *        }
 *
 *   Option B — Use JUnit @Nested classes inside this single file:
 *
 *      class ProfilesSpringTest {
 *          @Nested
 *          @SpringJUnitConfig(ProfilesApp.class)
 *          @ActiveProfiles("dev")
 *          class WhenDevProfileActive { ... }
 *
 *          @Nested
 *          @SpringJUnitConfig(ProfilesApp.class)
 *          @ActiveProfiles("prod")
 *          class WhenProdProfileActive { ... }
 *      }
 *      Import: import org.junit.jupiter.api.Nested;
 *
 *   Pick whichever you prefer. Option A is more idiomatic.
 *
 * IMPORTS
 *   import org.junit.jupiter.api.Test;
 *   import org.springframework.beans.factory.annotation.Autowired;
 *   import org.springframework.test.context.ActiveProfiles;
 *   import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
 *   import static org.assertj.core.api.Assertions.assertThat;
 *
 * WHY @ActiveProfiles MATTERS
 *   This is the test-only equivalent of --spring.profiles.active=dev.
 *   It's the cleanest way to verify profile-based bean wiring.
 *
 * BREAK IT
 *   - Remove @Profile from one of the implementations → both beans
 *     are registered → NoUniqueBeanDefinitionException.
 *   - Remove @ActiveProfiles → no profile is active → no bean → injection fails.
 * =====================================================================
 */
class ProfilesSpringTest {

    // TODO: pick Option A or B above and type it.
}
