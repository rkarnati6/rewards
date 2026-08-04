package com.learn.spring.boot.conditional;

/*
 * EXERCISE 9 — @ConditionalOnProperty
 * =====================================================================
 * This interface is COMPLETE. Do not modify.
 *
 * Two implementations: LegacyHandler (default) and NewHandler (opt-in
 * via the property feature.new=true). Whichever survives the
 * conditional evaluation is the one Spring registers as a bean.
 * =====================================================================
 */
public interface RequestHandler {
    String handle();
}
