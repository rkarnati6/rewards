package com.learn.spring.scopes;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/*
 * EXERCISE 5 — Bean scopes (continued)
 * =====================================================================
 *
 * GOAL
 *   Mark this as a Spring bean with PROTOTYPE scope.
 *   Prototype means: a NEW instance every time you ask the container
 *   for the bean. The container does NOT cache it.
 *
 * WHAT TO TYPE
 *   1. Add @Component above the class.
 *      Import: import org.springframework.stereotype.Component;
 *
 *   2. Add @Scope("prototype") above the class as well.
 *      Import: import org.springframework.context.annotation.Scope;
 *
 *      You can also use the constant:
 *        @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
 *      …but the string "prototype" is fine and more readable.
 *
 *   3. Implement next() the SAME WAY as SingletonCounter
 *      (increment count, return new value).
 *
 * EXPECTED RUNTIME BEHAVIOR
 *   Each ctx.getBean(PrototypeCounter.class) returns a FRESH instance.
 *   So two lookups, two next() calls each, give:
 *     PrototypeCounter: 1, 2  ← first lookup, same instance for both calls
 *     PrototypeCounter: 1, 2  ← second lookup, fresh instance, count resets
 *
 * GOTCHA — singleton holding a prototype
 *   If you @Autowire a prototype bean as a constructor field of a
 *   singleton, the singleton holds the SAME prototype reference for
 *   its whole life. That's because constructor injection runs once,
 *   when the singleton is built. To get a fresh prototype on demand,
 *   inject ObjectProvider<PrototypeCounter> and call .getObject()
 *   each time you need one.
 * =====================================================================
 */
@Component
@Scope("prototype")
public class PrototypeCounter {

    private int count = 0;

    public int next() {
        // TODO: increment count and return the new value
        return count++;
    }
}
