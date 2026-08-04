package com.learn.spring.scopes;

import org.springframework.stereotype.Component;

/*
 * EXERCISE 5 — Bean scopes (singleton vs prototype)
 * =====================================================================
 *
 * GOAL
 *   Mark this as a Spring bean using the DEFAULT (singleton) scope.
 *   "Singleton" in Spring means: ONE instance per ApplicationContext.
 *
 * WHAT TO TYPE
 *   1. Add @Component above the class. NO @Scope annotation needed —
 *      singleton is the default.
 *      Import: import org.springframework.stereotype.Component;
 *
 *   2. Implement next() to:
 *        - increment the count field
 *        - return the new value
 *
 * VERIFY
 *   ScopesApp will:
 *     - look up SingletonCounter twice (two separate getBean calls)
 *     - call next() on each lookup, twice each
 *   Because singleton means ONE instance, the count keeps going:
 *     SingletonCounter: 1, 2, 3, 4
 *
 * BREAK IT
 *   - Add @Scope("prototype") → output flips to fresh-instance behavior.
 * =====================================================================
 */
@Component

public class SingletonCounter {

    private int count = 0;

    public int next() {
        // TODO: increment count and return the new value
        return count++;
    }
}
