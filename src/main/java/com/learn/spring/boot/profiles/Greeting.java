package com.learn.spring.boot.profiles;

/*
 * EXERCISE 8 — @Profile
 * =====================================================================
 * This interface is COMPLETE. Do not modify.
 *
 * Two implementations will be provided — one for "dev", one for "prod".
 * Spring picks which one to register based on the active profile.
 * =====================================================================
 */
public interface Greeting {
    String message();
}
