# 04 — Spring Service & Transactions: Concepts

## What This Topic Covers
- The service layer pattern
- `@Transactional` — what it does under the hood
- Transaction propagation levels
- Isolation levels and what they prevent
- The 5 reasons `@Transactional` doesn't roll back
- Spring AOP basics (proxy mechanics)
- `@Async` and JMS

Read time: ~45 min. The `@Transactional` deep-dive here is **the most-asked Spring panel question**.

---

## 1. The Service Layer Pattern

In a typical Spring app:

```
Controller       (HTTP-facing — thin, just request/response handling)
     ↓
Service          (business logic — owns transactional boundaries)
     ↓
Repository       (data access — JPA, Mongo, JDBC)
```

The **service layer**:
- Owns the business logic
- Owns transactional boundaries (`@Transactional` lives here, NOT on controllers/repos)
- Coordinates multiple repositories
- Calls downstream services
- Publishes domain events

Why not put `@Transactional` on controllers? Because controllers handle HTTP concerns — they shouldn't reason about commit/rollback boundaries.

Why not on repos? Because a single business operation often spans multiple repo calls — the transaction needs to wrap them all, not each individually.

```java
@Service
@RequiredArgsConstructor
@Transactional                                    // class-level: every public method is transactional
public class OrderService {

    private final OrderRepository orderRepo;
    private final InventoryService inventoryService;
    private final ApplicationEventPublisher events;

    public Order placeOrder(PlaceOrderCommand cmd) {
        inventoryService.reserve(cmd.productId(), cmd.quantity());
        Order order = orderRepo.save(Order.from(cmd));
        events.publishEvent(new OrderPlaced(order.getId()));
        return order;
    }

    @Transactional(readOnly = true)              // override at method level for queries
    public Order findById(Long id) {
        return orderRepo.findById(id).orElseThrow(EntityNotFoundException::new);
    }
}
```

---

## 2. `@Transactional` — What It Actually Does

`@Transactional` instructs Spring to:
1. **Begin a transaction** (or join an existing one) before the method runs
2. **Commit** on successful return
3. **Roll back** on `RuntimeException` or `Error`
4. **Commit** on checked exceptions (by default — see gotchas)

Under the hood, Spring creates an **AOP proxy** around the bean. When you call `orderService.placeOrder(...)`, you're actually calling the proxy first. The proxy:
1. Opens a transaction via the configured `PlatformTransactionManager`
2. Invokes the real method
3. Commits or rolls back based on the outcome

### Visual

```
Caller → Proxy (begin tx) → Real Bean (your code) → Proxy (commit/rollback) → return
```

This is why **self-invocation** doesn't work — see the gotchas section.

### `readOnly = true`
Hint to JPA/Hibernate that no modifications are needed. Optimizations:
- Hibernate's flush mode set to MANUAL (no dirty checking — fewer SQL UPDATEs)
- Some DBs route to read replicas
- JDBC driver may take fast paths

NOT enforced — you can still write, but you'll defeat the purpose. Use on every read-only service method for free perf.

---

## 3. Propagation — Joining or Starting Transactions

When a transactional method calls another transactional method, what happens?

```java
@Transactional
public void outer() {
    inner();   // What happens here?
}

@Transactional(propagation = Propagation.REQUIRED)   // default
public void inner() { ... }
```

The `propagation` attribute controls this.

| Propagation | Behavior |
|---|---|
| **REQUIRED** (default) | Join existing tx, or start a new one if none. The 95% case. |
| **REQUIRES_NEW** | Always start a NEW tx, suspending the current one. Independent commit/rollback. |
| **SUPPORTS** | Use existing tx if present; run non-transactionally otherwise. |
| **MANDATORY** | Must have an existing tx; throw if none. |
| **NEVER** | Must NOT have a tx; throw if one exists. |
| **NOT_SUPPORTED** | Suspend any existing tx; run non-transactionally. |
| **NESTED** | Run in a savepoint within the current tx (rollback to savepoint, not whole tx). Requires JDBC support. |

### Real-world example — `REQUIRES_NEW`

You're writing audit logs in the middle of a business transaction:

```java
@Transactional
public void placeOrder(PlaceOrderCommand cmd) {
    // ... business logic ...
    auditService.log("Order placed: " + cmd);
    if (somethingFails) {
        throw new BusinessException();  // entire order tx rolls back
    }
}

@Transactional(propagation = Propagation.REQUIRES_NEW)
public class AuditService {
    public void log(String msg) {
        auditRepo.save(new AuditEntry(msg));
        // Commits independently — audit record persists even if outer tx rolls back
    }
}
```

`REQUIRES_NEW` ensures audit is durable regardless of business outcome.

---

## 4. Isolation Levels — What Concurrent Transactions See

When two transactions run concurrently, what does each see of the other's in-progress changes? That's controlled by **isolation level**.

| Level | Prevents |
|---|---|
| **READ UNCOMMITTED** | Nothing — can see uncommitted dirty data |
| **READ COMMITTED** | Dirty reads (Postgres default) |
| **REPEATABLE READ** | Dirty + non-repeatable reads (MySQL InnoDB default) |
| **SERIALIZABLE** | Dirty + non-repeatable + phantom reads (full serialization, slowest) |

### The three anomalies

**Dirty read**: Tx A reads row X. Tx B updates X. Tx A reads X again, sees B's change. Then B rolls back. A acted on phantom data.

**Non-repeatable read**: Tx A reads row X. Tx B updates X and commits. Tx A re-reads X — sees a different value within the same transaction.

**Phantom read**: Tx A queries `SELECT * WHERE status = 'ACTIVE'` — gets 10 rows. Tx B inserts a new ACTIVE row and commits. Tx A re-queries — gets 11 rows ("phantom" appeared).

### When to override the default

```java
@Transactional(isolation = Isolation.REPEATABLE_READ)
public void transferFunds(Long from, Long to, BigDecimal amount) { ... }
```

Higher isolation = more locks = lower throughput. Default is usually fine; bump up only when you NEED stronger consistency.

### Note for the panel
> "Default isolation in Postgres is READ COMMITTED; in MySQL InnoDB it's REPEATABLE READ. Spring's `@Transactional(isolation = DEFAULT)` means 'whatever the DB picks' — override explicitly when you need stronger guarantees, e.g., for financial transfers."

---

## 5. The 5 Reasons `@Transactional` Doesn't Roll Back

This is the most-asked Spring senior question. Memorize these.

### Reason 1 — Self-Invocation (the #1 gotcha)

```java
@Service
public class MyService {

    @Transactional
    public void outer() {
        this.inner();      // calls inner directly, NOT through the proxy
    }

    @Transactional
    public void inner() { ... }   // @Transactional IGNORED
}
```

Spring's AOP proxy only intercepts calls **from outside the bean**. `this.inner()` is a direct call on the target instance — bypasses the proxy. No transaction starts on `inner()`.

**Fix #1 (cleanest):** Move `inner()` to a separate bean. The call `otherBean.inner()` now goes through the proxy.

**Fix #2:** Inject self-reference (clunky):
```java
@Autowired
private MyService self;

public void outer() {
    self.inner();          // goes through the proxy
}
```

**Fix #3:** Use `AopContext.currentProxy()` (also clunky, requires `@EnableAspectJAutoProxy(exposeProxy = true)`).

This same gotcha applies to `@Async`, `@Cacheable`, `@PreAuthorize` — anything proxy-based.

### Reason 2 — Checked Exception

By default, Spring rolls back on `RuntimeException` or `Error`, but **commits on checked exceptions** (like `IOException`, `SQLException`). This is JPA-spec behavior.

```java
@Transactional
public void process() throws IOException {
    repo.save(...);
    throw new IOException("network failed");   // tx COMMITS! the save persists
}
```

**Fix:** specify rollback rule:
```java
@Transactional(rollbackFor = IOException.class)
// or
@Transactional(rollbackFor = Exception.class)   // roll back on any exception
```

### Reason 3 — Method Visibility (proxy can't intercept private methods)

```java
@Transactional
private void doStuff() { ... }       // @Transactional IGNORED — proxy can't intercept
```

Spring's CGLIB proxies can only override `public` methods. `private`, package-private, and `protected` methods are silently ignored when annotated with `@Transactional`.

**Fix:** make the method `public`.

### Reason 4 — try/catch Swallowing the Exception

```java
@Transactional
public void process() {
    try {
        riskyOp();
    } catch (RuntimeException e) {
        log.error("oops", e);   // exception swallowed, never propagates
    }
}
```

If no exception escapes the method, Spring sees a normal return → COMMITS. The exception was caught and silently ignored.

**Fix:** rethrow, OR explicitly mark the tx for rollback:
```java
@Transactional
public void process() {
    try {
        riskyOp();
    } catch (RuntimeException e) {
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        log.error("oops", e);
    }
}
```

### Reason 5 — Wrong Transaction Manager (multi-datasource setups)

If you have multiple `DataSource` beans (e.g., one for primary DB, one for reporting DB), Spring needs to know which `PlatformTransactionManager` to use:

```java
@Transactional("primaryTxManager")
public void doWork() { ... }
```

If you forget the name and have multiple, Spring picks one (often the wrong one) — resulting in a transaction on the wrong connection.

---

## 6. Spring AOP — How `@Transactional` Works Under the Hood

AOP = Aspect-Oriented Programming. Cross-cutting concerns (transactions, logging, security, caching) are pulled OUT of business code into "aspects".

### How Spring implements AOP — proxies

When Spring sees a `@Transactional` annotation, at startup it wraps the bean in a proxy:

**JDK Dynamic Proxy** — used when the target bean implements an interface:
```
SomeInterface (interface)
  ↑
JDK Proxy (implements SomeInterface, delegates to target)
SomeImpl (target — your @Service class)
```

**CGLIB Proxy** — used when the target has no interface (or `@EnableAspectJAutoProxy(proxyTargetClass = true)`):
```
SomeService (concrete class)
  ↑
SomeService$$EnhancerByCGLIB$$abc (subclass of SomeService, generated at runtime)
```

Spring picks JDK if interfaces exist; CGLIB otherwise. Spring Boot defaults to CGLIB now (since 2.0) for consistency.

### Key implications

- **`final` methods can't be intercepted** — the CGLIB subclass can't override them
- **`final` classes can't be proxied with CGLIB** at all
- **Self-invocation bypasses proxy** (covered above)
- **Method visibility** matters (also covered)

### Custom AOP — `@Aspect`

You can write your own aspects:

```java
@Aspect
@Component
public class LoggingAspect {

    @Around("@annotation(com.evernorth.LogExecution)")
    public Object logExecution(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            log.info("{} took {} ms", pjp.getSignature(), elapsed);
        }
    }
}

// Usage
@LogExecution
public Customer findById(Long id) { ... }
```

Pointcut expressions match where the aspect applies: by annotation, package, method signature, etc.

---

## 7. JMS — Asynchronous Messaging

JMS (Jakarta Messaging) is the older Java messaging API — point-to-point queues and pub/sub topics. You mentioned using JMS in your service tier.

### Producer
```java
@Service
@RequiredArgsConstructor
public class OrderEventProducer {
    private final JmsTemplate jmsTemplate;

    public void send(OrderPlaced event) {
        jmsTemplate.convertAndSend("order.placed.queue", event);
    }
}
```

### Consumer
```java
@Component
public class OrderEventConsumer {
    @JmsListener(destination = "order.placed.queue")
    public void onMessage(OrderPlaced event) {
        // process
    }
}
```

### Tie to transactions
JMS sends within a transactional method are coordinated with the DB transaction (via XA or "best-effort 1PC"). If the DB rollback happens, the JMS message is also rolled back (returned to queue).

In modern apps, **Kafka or cloud-native queues (SQS, Service Bus) are more common** than JMS, but the patterns are similar.

---

## 8. `@Async` — Fire-and-Forget Background Tasks

Run a method on a separate thread:

```java
@Configuration
@EnableAsync
public class AsyncConfig {
    @Bean
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor ex = new ThreadPoolTaskExecutor();
        ex.setCorePoolSize(4);
        ex.setMaxPoolSize(16);
        ex.setQueueCapacity(100);
        ex.setThreadNamePrefix("async-");
        ex.initialize();
        return ex;
    }
}

@Service
public class NotificationService {
    @Async
    public CompletableFuture<Void> sendWelcomeEmail(String email) {
        // runs on a thread from taskExecutor pool
        return CompletableFuture.completedFuture(null);
    }
}
```

### Gotchas (same as `@Transactional`)
- Self-invocation bypasses
- Must be `public`
- Must be in a Spring-managed bean
- Default executor is `SimpleAsyncTaskExecutor` — creates a new thread per call. **Configure your own** for production.

### `@Async` + virtual threads (Java 21)
Set `spring.threads.virtual.enabled=true` and Spring uses virtual threads for `@Async` and the embedded server's request thread pool. Massive concurrency for blocking I/O without code changes.

---

## 9. `@Scheduled` — Cron Jobs

```java
@Configuration
@EnableScheduling
public class SchedulingConfig {}

@Component
public class CleanupJob {
    @Scheduled(cron = "0 0 2 * * *")              // 2 AM every day
    public void purgeOldRecords() { ... }

    @Scheduled(fixedDelay = 60000)                // every 60 seconds after previous completion
    public void heartbeat() { ... }

    @Scheduled(fixedRate = 30000)                 // every 30 seconds regardless of duration
    public void poll() { ... }
}
```

In multi-pod deployments, **only one pod should run scheduled tasks** — otherwise they fire from every replica. Solutions: leader election (Spring Cloud / ShedLock library), dedicated scheduler service, or k8s CronJob external to the app.

---

## 10. Tying Back to Your Daily Work at Evernorth

You wrote: "I've utilized frameworks like Spring service, JMS, Spring Security."

A panelist will probe:
- "Why does `@Transactional` not roll back when called from another method in the same class?" → self-invocation bypasses proxy
- "Walk me through the proxy pattern Spring uses for `@Transactional`." → JDK vs CGLIB; intercepts public method calls; commits on success, rolls back on RuntimeException by default
- "How would you ensure audit logging happens even if the main transaction rolls back?" → `@Transactional(propagation = REQUIRES_NEW)` on the audit method, in a separate bean

---

## 11. Test Your Understanding

1. Where do you put `@Transactional` — controller, service, or repo? Why?
2. What's the default propagation level? When would you use REQUIRES_NEW?
3. List the 5 reasons `@Transactional` might not roll back.
4. Which exception types cause rollback by default?
5. What's the difference between JDK dynamic proxy and CGLIB proxy?
6. Why does self-invocation bypass `@Transactional`? (Same answer applies to `@Async`, `@Cacheable`.)
7. Default isolation level in Postgres? In MySQL?
8. Why would you mark a method `@Transactional(readOnly = true)`?

If you can rattle these off → you're ready.

---

## Next

That's all 4 Tier-1 concept files for today. Tomorrow morning:
1. Drill all 4 Q&A files (`02-qa.md`) for topics 1-4
2. Then move to topic 5 (`05-resilience4j/01-concepts.md`)

Take a break. Eat. Walk. **Sleep at a normal time.** No more reading tonight.
