# 05 — Resilience4j: Concepts

## What This Topic Covers
- Why fault tolerance matters in microservices
- Circuit Breaker — three states and how they work
- Retry strategy and when NOT to retry
- Bulkhead — preventing cascading failures
- Time Limiter, Rate Limiter
- Combining patterns
- Spring Boot integration

Read time: ~30 min.

---

## 1. Why Resilience Matters

In a microservice architecture, your service depends on many downstream services (database, cache, payment gateway, identity provider, internal microservices). **Any of them can fail or slow down.** Without resilience patterns:

- A slow downstream → your threads pile up waiting → request queue saturates → your service goes down
- One failure cascades into others — the "thundering herd" / "death spiral"
- Your error rate goes from 1% (downstream's actual problem) to 100% (your service is down too)

Resilience4j gives you decorators to wrap calls to downstreams with smart failure handling.

It replaced **Hystrix** (Netflix's older library, now in maintenance mode) — Resilience4j is lighter, modular, designed for Java 8+ functional style.

---

## 2. Circuit Breaker — The Big One

### The three states

```
                 (failures < threshold)
        ┌─────────────────────────────────┐
        │                                 │
        ▼                                 │
   ┌─────────┐                       ┌──────────┐
   │ CLOSED  │ ── failures exceed ──►│   OPEN   │
   │ (normal)│       threshold       │(fail fast│
   └─────────┘                       │  rejects)│
        ▲                            └────┬─────┘
        │                                 │
        │ test call                       │ wait duration elapses
        │ succeeds                        ▼
        │                            ┌──────────┐
        └────── permitted calls ─────│HALF_OPEN │
                                     │ (testing)│
                                     └──────────┘
                                     test calls fail → back to OPEN
```

| State | Meaning |
|---|---|
| **CLOSED** | Normal operation. Calls flow through. Failures counted. |
| **OPEN** | Failure threshold exceeded. Calls fail FAST without attempting downstream. Returns `CallNotPermittedException`. |
| **HALF_OPEN** | After waitDurationInOpenState, allow N test calls. If they succeed → CLOSED. If they fail → back to OPEN. |

The brilliance: when the downstream is broken, **you stop hammering it** (fail fast on your end). This gives the downstream room to recover, and your service keeps responding (with a fallback) instead of timing out.

### Key configuration

```yaml
resilience4j.circuitbreaker:
  instances:
    paymentService:
      slidingWindowSize: 100              # last 100 calls evaluated
      failureRateThreshold: 50            # if >50% failed, OPEN
      waitDurationInOpenState: 30s        # how long OPEN before HALF_OPEN
      permittedNumberOfCallsInHalfOpenState: 5
      slowCallRateThreshold: 50           # >50% slow calls also trips
      slowCallDurationThreshold: 2s       # what counts as "slow"
```

### What counts as a "failure"?

By default: any exception. Configure exceptions to ignore:
```yaml
recordExceptions: [java.io.IOException, java.util.concurrent.TimeoutException]
ignoreExceptions: [com.evernorth.NotFoundException]
```
Don't trip the breaker on a 404 from downstream — that's not "down", that's "not found". Only count infrastructure-level failures.

---

## 3. Retry — Transient Failure Recovery

For transient failures (network blips, momentary timeouts), retry can recover.

```yaml
resilience4j.retry:
  instances:
    paymentService:
      maxAttempts: 3
      waitDuration: 500ms
      retryExceptions: [java.io.IOException, org.springframework.web.client.HttpServerErrorException]
      ignoreExceptions: [com.evernorth.BusinessException]
      enableExponentialBackoff: true
      exponentialBackoffMultiplier: 2
```

**Don't retry on**:
- Client errors (4xx — your bad request) — retrying won't help
- Business exceptions (already-applied transactions, validation failures)
- Auth failures (won't suddenly succeed)

**Do retry on**:
- IOException, SocketTimeoutException
- 5xx server errors (downstream temporarily struggling)
- Connection pool timeouts

### Retry + Circuit Breaker

```
Call → Retry → CircuitBreaker → downstream
```
Retry happens INSIDE the circuit breaker scope. If retries exhaust, the breaker counts a failure. Combined effect: short-term blips → retries hide them; sustained failure → breaker opens.

---

## 4. Bulkhead — Resource Isolation

Named after a ship's watertight bulkheads (a leak in one compartment doesn't sink the ship).

A Bulkhead **limits concurrent calls** to a downstream. If too many threads are waiting on Service B, the rest are rejected — preventing your whole thread pool from being exhausted by one slow dependency.

Two flavors:

### Semaphore Bulkhead (default, lightweight)
Counts permits. `acquire()` takes one; `release()` returns one. Thread keeps its identity.

```yaml
resilience4j.bulkhead:
  instances:
    paymentService:
      maxConcurrentCalls: 10               # at most 10 in-flight
      maxWaitDuration: 100ms               # wait this long before rejecting
```

### Thread Pool Bulkhead (true isolation)
Each downstream gets its own thread pool. Calls run on that pool — never touch the main request pool.

```yaml
resilience4j.thread-pool-bulkhead:
  instances:
    paymentService:
      maxThreadPoolSize: 10
      coreThreadPoolSize: 5
      queueCapacity: 20
```

More overhead but stronger isolation. Use semaphore unless you need true isolation.

### Why bulkhead matters
Imagine your service has 200 HTTP threads. Service B starts hanging. Without bulkhead, all 200 threads end up blocked on B. Your service can't accept new requests for ANY endpoint — even ones that don't call B. With a bulkhead of 10 permits on B, only 10 threads can be tied up there; 190 remain available for other work.

---

## 5. TimeLimiter — Bounded Wait

Forces a `CompletableFuture` to complete within a timeout, otherwise cancels.

```yaml
resilience4j.timelimiter:
  instances:
    paymentService:
      timeoutDuration: 2s
      cancelRunningFuture: true
```

Different from HTTP read timeout — operates at the future level. Combine with CircuitBreaker so timeouts count as failures.

---

## 6. RateLimiter — Throttling Outbound Calls

Limits how many calls per period you make to a downstream:

```yaml
resilience4j.ratelimiter:
  instances:
    paymentService:
      limitForPeriod: 100         # max calls per period
      limitRefreshPeriod: 1s      # period length
      timeoutDuration: 50ms       # wait this long for a permit
```

Use case: respecting downstream's rate-limit contract; preventing self-DoS during retry storms.

---

## 7. Combining Patterns — The Decorator Stack

You typically combine multiple patterns. Order matters:

```
Bulkhead → TimeLimiter → CircuitBreaker → Retry → call
```

In Spring annotation form:
```java
@Bulkhead(name = "paymentService")
@TimeLimiter(name = "paymentService")
@CircuitBreaker(name = "paymentService", fallbackMethod = "fallbackPay")
@Retry(name = "paymentService")
public CompletableFuture<PaymentResponse> pay(PaymentRequest req) {
    return CompletableFuture.supplyAsync(() -> paymentClient.charge(req));
}

public CompletableFuture<PaymentResponse> fallbackPay(PaymentRequest req, Throwable t) {
    log.error("Payment failed, returning unavailable", t);
    return CompletableFuture.completedFuture(PaymentResponse.unavailable());
}
```

The Spring Boot starter handles the ordering correctly.

---

## 8. Fallback Methods

The `fallbackMethod` parameter on `@CircuitBreaker` specifies a method to call when the circuit is OPEN or the call fails:

```java
@CircuitBreaker(name = "paymentService", fallbackMethod = "fallbackPay")
public PaymentResponse pay(PaymentRequest req) { ... }

public PaymentResponse fallbackPay(PaymentRequest req, Throwable t) {
    return PaymentResponse.unavailable();
}
```

**Rules:**
- Same return type as the original
- Same parameters PLUS the exception as the last arg
- Must be in the same class
- Multiple fallbacks can match different exception types (signature-based)

### What should the fallback do?
- Return a default ("unavailable", "0", "[]") that downstream code can handle
- Return cached / stale data
- Return an empty response with a "degraded mode" header
- Trigger an async re-attempt

**DON'T** propagate the exception — that defeats the purpose.

---

## 9. Where to Put Resilience — Service Layer

Wrap the call **at the boundary** where you call the external dependency:

```
Controller        ← no resilience here
   ↓
Service           ← @CircuitBreaker, @Retry HERE
   ↓
External Client   ← call goes through resilience layer
```

Don't put it on the controller — you'd lose retry granularity for the same logical call. Don't put it in the repo — JPA does its own retry on connection issues. Put it where the business operation owns the call.

---

## 10. Observing Resilience4j

Resilience4j publishes metrics via Micrometer. With Actuator + Micrometer + Dynatrace/Splunk, you see:
- `resilience4j_circuitbreaker_state{state="closed/open/half_open"}`
- `resilience4j_circuitbreaker_calls{kind="successful/failed/not_permitted"}`
- `resilience4j_retry_calls{kind="successful_without_retry/successful_with_retry/failed/...}`

Alerting rule: alert when `circuitbreaker_state == "open"` for >5 minutes. That tells you a downstream is sustainedly broken.

---

## 11. Tying Back to Your Daily Work at Evernorth

You wrote: "I've also used Resilience4j for fault tolerance — configuring circuit breakers and retry patterns when calling slow downstream services."

If asked: "Tell me about a time you used Resilience4j in production":
> "On the Customer Support Portal, we called the legacy DataPower mainframe service for some compliance lookups. DataPower had unpredictable latency spikes — sometimes 200ms, sometimes 30s. We wrapped those calls with a circuit breaker (50% failure threshold over a 100-call window, 30s wait in OPEN), a 2s time limiter, and a thread-pool bulkhead of 10. When DataPower was struggling, we failed fast with a degraded response while the rest of the portal stayed responsive. Once the breaker entered HALF_OPEN and test calls succeeded, we resumed normal traffic."

That's a senior answer.

---

## 12. Test Your Understanding

1. What are the three Circuit Breaker states and how do you transition between them?
2. What's the difference between Semaphore Bulkhead and Thread Pool Bulkhead?
3. When should you NOT retry?
4. What's the typical decorator order when combining patterns?
5. What should a fallback method do (and not do)?
6. Where in the architecture (controller / service / repo) does resilience live?
7. Why does the circuit breaker stop "hammering" a broken downstream?

If yes to all → you're ready for Q&A.

---

## Next

After reading this, drill `02-qa.md`. Then move to topic 6 (Hazelcast).
