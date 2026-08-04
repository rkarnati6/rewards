package com.learn.spring.boot.profiles;

/*
 * EXERCISE 8 — @Profile (dev variant)
 * =====================================================================
 *
 * GOAL
 *   Mark this bean so it's ONLY registered when the "dev" profile is
 *   active.
 *
 * WHAT TO TYPE
 *   1. @Component above the class.
 *      Import: import org.springframework.stereotype.Component;
 *
 *   2. @Profile("dev") above the class.
 *      Import: import org.springframework.context.annotation.Profile;
 *
 *   3. Implement message() to return:
 *        "Hello from DEV environment!"
 *
 * NOTES ON @Profile
 *   - @Profile("dev")     → active only when dev profile is on
 *   - @Profile("!prod")   → active in everything except prod (negation)
 *   - @Profile({"dev","test"})  → either dev OR test
 *   - @Profile("dev & !heavy")  → expression syntax (Spring 5.1+)
 *
 *   Profiles activate via:
 *     • Command line: --spring.profiles.active=dev
 *     • Env var:     SPRING_PROFILES_ACTIVE=dev
 *     • Property:    spring.profiles.active=dev (in application.yml)
 *     • Programmatic: ctx.getEnvironment().setActiveProfiles("dev")
 *
 * BREAK IT
 *   - Comment out @Profile → bean is always registered. With both Dev
 *     and Prod registered, Spring throws NoUniqueBeanDefinitionException.
 *   - Activate neither profile → no Greeting bean → injection fails.
 * =====================================================================
 */
public class DevGreeting implements Greeting {

    @Override
    public String message() {
        // TODO: return the dev message
        return null;
    }
}
