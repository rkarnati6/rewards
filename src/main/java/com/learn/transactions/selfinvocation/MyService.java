package com.learn.transactions.selfinvocation;

/*
 * EXERCISE 4.1 — Self-Invocation Gotcha
 * =====================================================================
 *
 * GOAL
 *   Demonstrate that calling a @Transactional method via `this.x()` from
 *   another method in the same class BYPASSES the AOP proxy → no
 *   transaction starts → no rollback even on RuntimeException.
 *
 *   Then fix it by calling through a self-injected reference.
 *
 * WHAT TO TYPE
 *
 *   1. Add @Service above the class.
 *      Import: import org.springframework.stereotype.Service;
 *
 *   2. Add the LogEntryRepository field, and a self-reference field
 *      (@Lazy required to break the circular self-injection):
 *
 *        private final LogEntryRepository repo;
 *        private final MyService self;
 *
 *      Constructor:
 *        public MyService(LogEntryRepository repo, @Lazy MyService self) {
 *            this.repo = repo;
 *            this.self = self;
 *        }
 *      Imports:
 *        import org.springframework.context.annotation.Lazy;
 *
 *   3. Implement outerBroken() (NOT @Transactional):
 *        public void outerBroken() {
 *            System.out.println("[outerBroken] calling this.innerSaveAndThrow()");
 *            try {
 *                this.innerSaveAndThrow();             // bypasses proxy
 *            } catch (RuntimeException e) {
 *                System.out.println("[outerBroken] caught: " + e.getMessage());
 *            }
 *        }
 *
 *   4. Implement outerFixed() (NOT @Transactional):
 *        public void outerFixed() {
 *            System.out.println("[outerFixed] calling self.innerSaveAndThrow()");
 *            try {
 *                self.innerSaveAndThrow();             // goes through proxy
 *            } catch (RuntimeException e) {
 *                System.out.println("[outerFixed] caught: " + e.getMessage());
 *            }
 *        }
 *
 *   5. Implement innerSaveAndThrow() WITH @Transactional:
 *
 *        @Transactional
 *        public void innerSaveAndThrow() {
 *            repo.save(new LogEntry("inner ran"));
 *            System.out.println("[inner] saved log entry");
 *            throw new RuntimeException("forced rollback");
 *        }
 *      Import: import org.springframework.transaction.annotation.Transactional;
 *
 * WHY THIS MATTERS
 *   The proxy sits between EXTERNAL callers and the bean. `this.x()`
 *   is an internal call — it goes straight to the target instance,
 *   skipping the proxy. No proxy → no @Transactional behavior.
 *
 *   This is the #1 gotcha for @Transactional, @Async, @Cacheable,
 *   @PreAuthorize — anything proxy-based.
 *
 * VERIFY
 *   Run SelfInvocationApp. Output:
 *     [outerBroken] calling this.innerSaveAndThrow()
 *     [inner] saved log entry
 *     [outerBroken] caught: forced rollback
 *     count after broken call: 1     ← @Transactional was IGNORED
 *
 *     [outerFixed] calling self.innerSaveAndThrow()
 *     [inner] saved log entry
 *     [outerFixed] caught: forced rollback
 *     count after fixed call:   1    ← still 1 from broken call;
 *                                       the new save was rolled back
 *
 * BREAK IT
 *   - Replace @Transactional with @Transactional(propagation=NEVER) →
 *     get IllegalTransactionStateException when a parent transaction exists.
 *   - Inject `MyService self` WITHOUT @Lazy → circular dependency at startup.
 * =====================================================================
 */
public class MyService {

    public void outerBroken() {
        // TODO
    }

    public void outerFixed() {
        // TODO
    }

    public void innerSaveAndThrow() {
        // TODO — annotate with @Transactional, save, throw
    }
}
