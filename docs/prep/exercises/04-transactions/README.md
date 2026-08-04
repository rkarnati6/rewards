# Topic 04 — Spring Service & Transactions: Hands-on

Three exercises for the most-asked senior interview topic. Each demonstrates a `@Transactional` gotcha and the fix.

## Layout

```
src/main/java/com/learn/transactions/
├── selfinvocation/   ← The proxy-bypass gotcha (Reason 1 of 5)
├── rollback/         ← RuntimeException vs checked exception (Reason 2)
└── propagation/      ← REQUIRES_NEW for audit-style logging
```

Tests are in `src/test/java/com/learn/transactions/`.

The exercises use the rewards app's existing JPA setup (H2 in-memory) plus a small `LogEntry` entity per exercise — so you can see the actual rollback behavior.

## Exercise 4.1 — Self-Invocation

**File:** `selfinvocation/MyService.java`

**Goal:** Demonstrate that `this.transactionalMethod()` bypasses the AOP proxy → no transaction starts → no rollback.

**Expected output (broken behavior):**
```
[outer] called inner via this.inner() — no tx
[inner] saving log entry...
[inner] throwing RuntimeException
[main] count after: 1   ← WRONG! Should be 0 if rollback worked
```

**Fix:** call via a self-injected reference instead of `this`.

## Exercise 4.2 — Rollback Rules

**File:** `rollback/PaymentService.java`

**Goal:** Show that checked exceptions DO NOT trigger rollback by default — only `RuntimeException` and `Error`.

**Expected output (default behavior):**
```
[charge] saving payment
[charge] throwing IOException
[main] count after IOException: 1   ← WRONG! Save committed despite exception
```

**Fix:** `@Transactional(rollbackFor = Exception.class)`.

## Exercise 4.3 — REQUIRES_NEW Propagation

**File:** `propagation/AuditService.java`

**Goal:** Demonstrate that `Propagation.REQUIRES_NEW` lets an audit log persist even when the outer transaction rolls back.

**Expected output:**
```
[order] starting
[audit] writing entry (in REQUIRES_NEW tx)
[audit] committed independently
[order] throwing — outer tx rolls back
[main] order count: 0   ← outer rolled back
[main] audit count: 1   ← inner committed independently
```

## Run

```bash
mvn -q exec:java -Dexec.mainClass="com.learn.transactions.selfinvocation.SelfInvocationApp"
mvn -q exec:java -Dexec.mainClass="com.learn.transactions.rollback.RollbackApp"
mvn -q exec:java -Dexec.mainClass="com.learn.transactions.propagation.PropagationApp"
```

Each `*App.java` is fully implemented — you only fill in the service classes.
