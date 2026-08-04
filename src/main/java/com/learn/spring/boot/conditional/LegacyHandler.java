package com.learn.spring.boot.conditional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/*
 * EXERCISE 9 — @ConditionalOnProperty (default / legacy path)
 * =====================================================================
 *
 * GOAL
 *   This bean is the DEFAULT — registered when feature.new is FALSE
 *   or NOT SET at all.
 *
 * WHAT TO TYPE
 *   1. @Component above the class.
 *      Import: import org.springframework.stereotype.Component;
 *
 *   2. Above the class, add the conditional:
 *
 *        @ConditionalOnProperty(
 *            name = "feature.new",
 *            havingValue = "false",
 *            matchIfMissing = true)
 *
 *      Import: import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
 *
 *      What this does:
 *        - If feature.new is set to "false" → register this bean.
 *        - If feature.new is NOT set at all → register (matchIfMissing=true).
 *        - If feature.new is "true" → DO NOT register.
 *
 *   3. Implement handle() to return:
 *        "[LegacyHandler] handling request the legacy way"
 *
 * BREAK IT
 *   - Remove `matchIfMissing = true` → if you don't set the property
 *     at all, this bean isn't registered → NoSuchBeanDefinitionException.
 * =====================================================================
 */
@Component
@ConditionalOnProperty(
        name = "feature.new",
        havingValue = "false",
        matchIfMissing = true
    )
public class LegacyHandler implements RequestHandler {

    @Override
    public String handle() {
        // TODO: return the legacy message
        return "[LegacyHandler] handling request the legacy way";
    }
}
