package com.learn.spring.scopes;

/*
 * TEST 5 — Spring test for singleton vs prototype scopes
 * =====================================================================
 *
 * GOAL
 *   Prove with assertions what the ScopesApp output shows visually:
 *     - Singleton: same instance across getBean() calls.
 *     - Prototype: different instance per getBean() call.
 *
 *   This test only exists in the Spring style — scope behavior is
 *   fundamentally a property of the ApplicationContext, so there's no
 *   meaningful Mockito version.
 *
 * WHAT TO TYPE
 *   1. Class-level: @SpringJUnitConfig(ScopesApp.class)
 *
 *   2. @Autowired ApplicationContext field (so we can call getBean
 *      ourselves multiple times):
 *
 *        @Autowired
 *        ApplicationContext ctx;
 *      Import: import org.springframework.context.ApplicationContext;
 *
 *   3. Two @Test methods:
 *
 *        @Test
 *        void singletonReturnsSameInstanceEachLookup() {
 *            SingletonCounter a = ctx.getBean(SingletonCounter.class);
 *            SingletonCounter b = ctx.getBean(SingletonCounter.class);
 *            assertThat(a).isSameAs(b);                 // reference equality
 *        }
 *
 *        @Test
 *        void prototypeReturnsFreshInstanceEachLookup() {
 *            PrototypeCounter a = ctx.getBean(PrototypeCounter.class);
 *            PrototypeCounter b = ctx.getBean(PrototypeCounter.class);
 *            assertThat(a).isNotSameAs(b);              // different references
 *        }
 *
 *      isSameAs / isNotSameAs use `==` (reference equality), not equals.
 *      That's exactly what we need for "is it the same instance?".
 *
 * BONUS — verify the prototype's count actually resets:
 *
 *        @Test
 *        void prototypeCountResetsBetweenLookups() {
 *            PrototypeCounter a = ctx.getBean(PrototypeCounter.class);
 *            a.next(); a.next();                   // a is now at 2
 *
 *            PrototypeCounter b = ctx.getBean(PrototypeCounter.class);
 *            assertThat(b.next()).isEqualTo(1);    // fresh instance
 *        }
 *
 * WHY THIS MATTERS
 *   - This is the kind of behavior you can ONLY verify by loading a
 *     real Spring context. No Mockito equivalent.
 *   - In production code, scope mistakes (sharing state in a
 *     "singleton" that should have been prototype, or vice versa)
 *     cause subtle, hard-to-find bugs. Tests like this catch them.
 *
 * BREAK IT
 *   - Remove @Scope("prototype") from PrototypeCounter →
 *     prototypeReturnsFreshInstanceEachLookup() fails because the
 *     bean is now a singleton — same reference is returned twice.
 *   - The error message ("expected: not same as ... but was: same as")
 *     literally tells you what changed.
 * =====================================================================
 */
class ScopesSpringTest {

    // TODO: @SpringJUnitConfig(ScopesApp.class), @Autowired ApplicationContext,
    //       two @Test methods (one each for singleton and prototype).
}
