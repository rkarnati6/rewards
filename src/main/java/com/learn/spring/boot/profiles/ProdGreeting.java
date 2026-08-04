package com.learn.spring.boot.profiles;

/*
 * EXERCISE 8 — @Profile (prod variant)
 * =====================================================================
 *
 * GOAL
 *   Same shape as DevGreeting, but for the "prod" profile.
 *
 * WHAT TO TYPE
 *   1. @Component above the class.
 *   2. @Profile("prod") above the class.
 *   3. Implement message() to return:
 *        "Hello from PROD environment!"
 * =====================================================================
 */
public class ProdGreeting implements Greeting {

    @Override
    public String message() {
        // TODO: return the prod message
        return null;
    }
}
