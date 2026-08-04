package com.learn.spring.boot.conditional;

/*
 * EXERCISE 9 — @ConditionalOnProperty (new / opt-in path)
 * =====================================================================
 *
 * GOAL
 *   This bean is registered ONLY when feature.new=true.
 *
 * WHAT TO TYPE
 *   1. @Component above the class.
 *
 *   2. Above the class, add the conditional:
 *
 *        @ConditionalOnProperty(name = "feature.new", havingValue = "true")
 *
 *      Note: NO matchIfMissing here. We want this bean OFF by default.
 *
 *   3. Implement handle() to return:
 *        "[NewHandler] handling request the new way"
 *
 * THE BIG IDEA
 *   Now exactly ONE of (LegacyHandler, NewHandler) will be registered
 *   at any time, controlled by a single property. This is feature-flag
 *   wiring at the bean level. It's also the EXACT same mechanism Spring
 *   Boot uses to decide whether to auto-configure DataSource, Mongo,
 *   Kafka, etc.
 *
 * BREAK IT
 *   - Set feature.new=true AND remove the legacy bean's
 *     matchIfMissing/havingValue gating → both register →
 *     NoUniqueBeanDefinitionException at startup.
 *   - Misspell the property name (feature.neww=true) → New isn't
 *     activated. Use Actuator's /actuator/conditions in real apps to
 *     debug why a bean wasn't registered.
 * =====================================================================
 */

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "feature.new",
        havingValue = "true"
)
public class NewHandler implements RequestHandler {

    @Override
    public String handle() {
        // TODO: return the new message
        return "[NewHandler] handling request the new way";
    }
}
