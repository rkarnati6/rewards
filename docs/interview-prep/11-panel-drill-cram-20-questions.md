# Panel Drill Cram — 20 Questions

> **Source:** Last night's rapid-fire drill across Spring Core, Spring Boot, REST, Core Java (5 questions each = 20 total).
> **Use:** One-page review before the panel. Read each answer aloud once. Note the **Gotchas** sections — those are the spots that lost points in drill.
> **Rule:** Answer with the **clean panel shape** first, then the example. Do NOT lead with examples.

---

## How to use this document

For each question:
- **Q** — what the panel asks
- **Clean panel shape** — say this aloud, ~30–45 seconds, in this order
- **Gotchas** — what you got wrong in drill / what NOT to say
- **One-line zinger** — the senior-level marker that separates "I use this" from "I understand this"

If you freeze in the actual panel, use:
> *"I haven't worked with that specific feature, but my understanding is..."*
> *"I don't know that one cold, but I'd approach it by..."*

Never fabricate. Honest scope-limiting > bluff.

---

# SPRING CORE

## Q1. Why is constructor injection preferred over field injection? Give 3 reasons.

**Clean panel shape:**
> "Three reasons: one — testability, I can `new Service(mock)` without Spring, no reflection, no `@SpringBootTest`. Two — immutability, fields can be `final`. Three — circular dependencies fail fast at startup with `BeanCurrentlyInCreationException` instead of producing half-built beans at runtime."

**Gotchas:**
- ❌ Don't say "singleton beans with final" — singleton scope is unrelated to injection style.
- ✅ Lead with **testability**. That's the #1 reason.

**Zinger:** *"Testability — that's the one that matters in practice."*

---

## Q2. Walk me through the Spring bean lifecycle.

**Clean panel shape:**
> "Container starts → bean definitions loaded → instantiate (constructor) → populate fields (DI) → aware callbacks (BeanNameAware, ApplicationContextAware) → `postProcessBeforeInitialization` → `@PostConstruct` → `afterPropertiesSet` (InitializingBean) → custom init-method → `postProcessAfterInitialization` (**AOP proxies wrap here**) → bean ready. Shutdown: `@PreDestroy` → `DisposableBean.destroy`."

**Gotchas:**
- Drill miss: skipped `postProcessBeforeInitialization` and went straight from `@PostConstruct` to after-init.
- Order matters — say it in sequence, don't jump.

**Zinger:** *"AOP proxies wrap during `postProcessAfterInitialization` — which is why self-invocation bypasses `@Transactional`."* (Ties to the @Transactional gotcha tomorrow morning.)

---

## Q3. @Component vs @Bean.

**Clean panel shape:**
> "`@Component` is class-level and gets auto-scanned — I use it for my own classes. `@Bean` is method-level inside a `@Configuration` class — I use it when I need to register a class I don't own, like a third-party HTTP client or a `DataSource`, or when I need conditional logic to decide which implementation to construct."

**Gotchas:**
- ❌ Don't ramble. The structural difference is class-level vs method-level — lead with that.
- `@Bean` methods can take parameters (Spring auto-wires them). `@Component` can't do conditional creation.

**Zinger:** *"@Bean lets you put conditional logic in the factory method — `if (cond) return new ImplA(); else return new ImplB();`. `@Component` can't do that."*

---

## Q4. How does Spring resolve circular dependencies, and when does it fail?

**Clean panel shape:**
> "Spring uses a three-tier singleton cache. When A needs B and B needs A: it half-creates A — runs the constructor, exposes an early reference via the cache — then builds B, which sees the half-built A, then finishes wiring A. This works for **field or setter injection** because the constructor runs to completion before the cycle resolves. It **fails for constructor injection on both sides** — `BeanCurrentlyInCreationException` at startup. Workarounds: `@Lazy`, refactor into a third bean, or use `ApplicationEventPublisher` to decouple — but circular deps are a design smell, the right fix is refactor."

**Gotchas:**
- ❌ Don't just say "it fails at startup" — be specific about WHICH case fails.
- ✅ Two parts to the question: *how it resolves* AND *when it fails*. Answer both.

**Zinger:** *"`@Lazy` is a band-aid. The right fix is to refactor — extract a third bean."*

---

## Q5. @Service vs @Component vs @Repository vs @Controller.

**Clean panel shape:**
> "All four register a bean — they're all `@Component` under the hood. `@Service` and `@Component` are semantic only, no behavioral difference. `@Repository` adds **exception translation** — native JDBC/JPA exceptions get wrapped in Spring's `DataAccessException` hierarchy. `@Controller` registers an MVC handler returning view names; `@RestController = @Controller + @ResponseBody` for REST APIs serializing to JSON."

**Gotchas:**
- ❌ **CRITICAL:** `@Service` does NOT provide transactional support. Don't ever say that. Transactional behavior comes from `@Transactional`, full stop.
- ❌ Don't blur `@Controller` (returns view names) with `@RestController` (returns body).

**Zinger:** *"`@Repository` is the only one of the four with real behavior — exception translation into `DataAccessException`."*

---

# SPRING BOOT

## Q6. How does @EnableAutoConfiguration actually work?

**Clean panel shape:**
> "`@SpringBootApplication` includes `@EnableAutoConfiguration`, which imports `AutoConfigurationImportSelector`. The selector reads `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` from every JAR on the classpath. Each candidate auto-config class is gated by `@Conditional*` annotations — `@ConditionalOnClass`, `@ConditionalOnProperty`, `@ConditionalOnMissingBean`. Surviving auto-configs register `@Bean` methods, and each `@Bean` is itself `@ConditionalOnMissingBean` — so if you define your own `DataSource`, yours wins and the auto-config skips its default."

**Gotchas:**
- ❌ Don't say "reads from pom.xml" — pom.xml is build-time, Spring Boot is runtime. It reads the **classpath**.
- Boot 2.x used `META-INF/spring.factories`. Boot 3.x uses `AutoConfiguration.imports`.

**Zinger:** *"The genius is `@ConditionalOnMissingBean` — your beans always win, auto-config is just a fallback."*

---

## Q7. Spring profiles activation + precedence (highest wins first).

**Clean panel shape:**
> "Profiles are activated by setting `spring.profiles.active`. Precedence top-down:
> 1. Command-line args (`--spring.profiles.active=prod`)
> 2. OS env vars (`SPRING_PROFILES_ACTIVE=prod`)
> 3. JVM system properties (`-Dspring.profiles.active=prod`)
> 4. `application-{profile}.yml` (profile-specific, outside the jar)
> 5. `application.yml` / `application.properties` (default, inside the jar)
>
> `@Profile("dev")` on a bean controls whether it registers for the active profile. `spring.profiles.include` adds profiles on top."

**Gotchas:**
- ❌ Drill miss: had the order roughly backwards. Memorize: **Command-line > env > JVM > profile-specific > default.**
- ❌ Don't confuse `@Profile` with `@ConfigurationProperties`. They are different annotations. `@ConfigurationProperties` binds external props into a POJO; nothing to do with profiles.

**Zinger:** *"Command-line beats env beats JVM beats profile-specific beats default."*

---

## Q8. @ConditionalOnMissingBean vs @ConditionalOnBean.

**Clean panel shape:**
> "`@ConditionalOnMissingBean(Foo.class)` fires when no bean of type `Foo` exists — Spring Boot uses this everywhere to provide defaults that defer to user-defined beans. `@ConditionalOnBean(Foo.class)` fires when a bean of type `Foo` does exist — I'd use it to chain dependencies, like 'register my metrics exporter only if a `MeterRegistry` is present.'"

**Gotchas:**
- `@ConditionalOnBean` is **order-sensitive** — the target bean must already be registered when the condition evaluates. May need `@AutoConfigureAfter` to enforce ordering.

**Example to memorize:**
```java
@Bean
@ConditionalOnMissingBean(DataSource.class)
public DataSource dataSource() { ... }  // Boot's default — yours wins if you defined one

@Bean
@ConditionalOnBean(MeterRegistry.class)
public MyMetricsExporter exporter(MeterRegistry registry) { ... }
```

**Zinger:** *"`@ConditionalOnBean` is order-sensitive — if the target's in another auto-config, you need `@AutoConfigureAfter`."*

---

## Q9. What does spring-boot-starter-web contain?

**Clean panel shape:**
> "`spring-boot-starter-web` pulls Spring MVC — `spring-web` and `spring-webmvc` — embedded Tomcat, Jackson for JSON, and the core Boot infrastructure. The value isn't just convenience — Boot publishes a BOM with tested-compatible versions for every transitive dep, so I declare one starter and don't pick versions myself. And starters are swappable — I can exclude `spring-boot-starter-tomcat` and pull `spring-boot-starter-jetty` instead."

**Gotchas:**
- ❌ `spring-aop` is NOT in `spring-boot-starter-web`. Don't list things you're guessing. AOP comes from `spring-boot-starter-aop`.
- ❌ Be precise: it's `spring-web + spring-webmvc`, not "spring rest."

**Zinger:** *"Starters work because of the BOM — version management is the real value, not the dep list."*

---

## Q10. Actuator endpoints — what to expose, what to never expose.

**Clean panel shape:**
> "Expose publicly: `health`, `info`, `liveness`, `readiness`. Never expose without auth: `env`, `configprops` (leak DB passwords and secrets — worst offenders), `heapdump` (memory dumps contain tokens/PII), `beans` and `mappings` (fingerprint the architecture), `threaddump` and `httpexchanges` (leak request data and Authorization headers), `shutdown`, `loggers`. Standard pattern: separate management port, Spring Security on `/actuator/**`, `show-details: when-authorized` for health."

**Config to memorize:**
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
        exclude: env,beans,mappings,httpexchanges
  endpoint:
    health:
      show-details: when-authorized   # NEVER 'always' in prod
  server:
    port: 9090   # separate port, firewalled
```

**Gotchas:**
- ❌ Don't miss `env` and `configprops` — they're worse than `heapdump`.

**Zinger:** *"`env` and `configprops` are the biggest leakers — they expose every bound config property including secrets."*

---

# REST

## Q11. HTTP verb idempotency.

**Clean panel shape:**
> "Two different properties — keep them separate. **Safe** = no server state change at all: GET, HEAD, OPTIONS. **Idempotent** = repeating N times has the same effect as 1 call: GET, HEAD, OPTIONS, PUT, DELETE. POST is neither. PATCH depends. DELETE proves they're different — it changes state (not safe) but calling it 5 times gives the same result as 1 call (idempotent).
> Why it matters operationally: load balancers, service meshes, and retry libraries safely re-fire idempotent requests on network failures. For POST you use an `Idempotency-Key` header (Stripe pattern) — server stores `(key → response)` and returns the cached response on duplicate request."

**Gotchas:**
- ❌ **CRITICAL:** Don't say "idempotent = no change on resource." That's the definition of SAFE, not idempotent.
- The operational "why" (retry safety) is half the question.

**Zinger:** *"DELETE is idempotent but not safe — that's the proof these are different properties."*

---

## Q12. Exception handling in a Spring Boot REST API.

**Clean panel shape:**
> "Global `@RestControllerAdvice` with specific `@ExceptionHandler` methods. Two validation paths:
> - `@Valid @RequestBody` → `MethodArgumentNotValidException` → 400
> - `@Validated` on the controller class + constraints on `@RequestParam`/`@PathVariable` → `ConstraintViolationException` → 400
>
> Business errors map to 404/409/422 via custom exceptions. Generic `Exception.class` handler last — logs the stack server-side, returns a `ProblemDetail` (RFC 7807) with a `traceId` from MDC, never leaks internals. Order matters: most-specific handlers first, `Exception.class` last."

**Status code map:**

| Error                       | Status | Exception                                                          |
| --------------------------- | ------ | ------------------------------------------------------------------ |
| Malformed JSON, missing req | 400    | `MethodArgumentNotValidException`, `HttpMessageNotReadableException` |
| Param constraint            | 400    | `ConstraintViolationException`                                     |
| Business rule               | 422    | Custom                                                             |
| Not found                   | 404    | Custom `*NotFoundException`                                        |
| Conflict / dup              | 409    | Custom or `OptimisticLockingFailureException`                      |
| Unhandled                   | 500    | `Exception.class` catch-all                                        |

**Gotchas:**
- ❌ Don't say `BadRequestException` — not a real Spring exception. Name the actual types.
- ❌ Generic `Exception.class` handler must NOT leak stack trace — log it, return traceId only.

**Zinger:** *"All responses go through `ProblemDetail` for RFC 7807 compliance — clients get a standard machine-readable error shape."*

---

## Q13. @Valid vs @Validated.

**Clean panel shape:**
> "`@Valid` is Jakarta Bean Validation — used on method params, fields, `@RequestBody`. No validation groups. `@Validated` is Spring's — used on the **controller class** to enable parameter-level constraints like `@Min(1)` on `@RequestParam` / `@PathVariable`. Also supports validation groups.
> Two rules: `@Valid` on `@RequestBody` validates the DTO and nested objects. `@Validated` on the controller class is required to make constraints on `@RequestParam`/`@PathVariable` actually fire — without it they're silently ignored.
> Different exceptions: `@Valid` body validation fails → `MethodArgumentNotValidException`; `@Validated` param validation fails → `ConstraintViolationException`. You need both handlers in `@RestControllerAdvice`."

**Zinger:** *"Without `@Validated` on the class, your `@Min(1)` on a `@RequestParam` is silently ignored."*

---

## Q14. API versioning strategies.

**Clean panel shape:**
> "Four strategies: URI path (`/api/v1/...`), custom header (`Accept-Version: 1`), media type (`Accept: application/vnd.example.v1+json`), query param (`?version=1` — avoid, query is for filtering). For a new public API I'd use URI versioning — most visible, easy for gateways to route, easy to cache, easy to grep client code for callers of `/v1/`. I'd only bump on **truly breaking changes**: removing or renaming fields, type changes, restructuring, tightening validation. **Adding fields is NOT breaking** — well-designed JSON clients ignore unknown fields. Deprecation policy: announce, 6+ month window, set `Deprecation: true` and `Sunset` headers on the deprecated version, run both in parallel."

**Gotchas:**
- ❌ "Bump version when fields change" — wrong. Adding fields ≠ breaking.
- ❌ Drill miss: only named one strategy. Memorize all four.

**Zinger:** *"`Sunset` and `Deprecation` headers — clients can detect end-of-life programmatically and migrate."*

---

## Q15. Pagination — offset vs cursor.

**Clean panel shape:**
> "Default offset/page-based with Spring Data — take a `Pageable` parameter, return `Page<T>`, Spring auto-binds `?page=0&size=20&sort=date,desc` from query params. Switch to cursor-based when the dataset is large enough that `OFFSET` scans hurt (OFFSET 100000 makes the DB scan and discard 100K rows), or when data is real-time and offsets can shift between calls. Cursor uses an indexed `WHERE` clause on a tuple like `(timestamp, id)` — O(1) per page, stable, but no random-access jumping. Always cap max page size to avoid OOM."

**Code shape to memorize:**
```java
@GetMapping("/transactions")
public Page<TransactionResponse> list(Pageable pageable) {
    return repo.findAll(pageable).map(TransactionResponse::from);
}
```

**Gotchas:**
- ❌ Don't skip the "when cursor over offset" part — that was half the question.
- Cursor needs a **tuple** sort key (e.g., `(timestamp, id)`) to break ties — single-column cursors duplicate/skip rows.

**Zinger:** *"Cap max page size — otherwise `?size=1000000` will OOM you."*

---

## Q16. How do you handle concurrent updates to the same resource?

**Clean panel shape:**
> "**Optimistic locking.** Add a `@Version` field on the JPA entity — JPA includes it in the `UPDATE ... WHERE id = ? AND version = ?` clause and throws `OptimisticLockException` if the row's version moved since I read it. At the HTTP layer, server returns the version as an `ETag` on GET; clients must send it back as `If-Match` on PUT/PATCH. Version mismatch → **412 Precondition Failed**, client re-reads and retries. Fall back to pessimistic locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) for high-contention rows where retries hurt UX. `synchronized` is wrong here — it's in-process only, useless across pods behind a load balancer."

**Honest scope-limiter (if pushed on production experience):**
> "I haven't implemented the full ETag + If-Match flow end-to-end in production — most services I've worked on used last-write-wins where business tolerated it. But conceptually I'd approach it with `@Version` + 412 on mismatch."

**Gotchas:**
- ❌ **CRITICAL:** Don't say `synchronized`. It's in-process; useless across pods.
- ✅ Be honest if asked about hands-on experience — never bluff implementation depth.

**Zinger:** *"`synchronized` doesn't work across pods — that's a single-JVM monitor lock. For HTTP concurrency, you need optimistic locking with ETag/If-Match."*

---

# CORE JAVA

## Q17. How does HashMap work internally? Java 8 change?

**Clean panel shape:**
> "HashMap is an array of nodes — default capacity 16, load factor 0.75. To insert: compute `key.hashCode()`, spread the bits with `h ^ (h >>> 16)` so weak hashCodes still scatter, bucket index is `hash & (capacity - 1)` — works because capacity is always a power of 2. Each bucket starts as a linked list. **In Java 8, when a bucket exceeds 8 entries it converts to a Red-Black tree** — lookup goes from O(n) to O(log n), which mitigates hash-flooding attacks. When `size > capacity × loadFactor`, the map doubles capacity and rehashes everything. The `equals`/`hashCode` contract is critical — same hashCode lands keys in the same bucket; `equals` decides identity within the bucket. Break the contract and you get silent data loss."

**Gotchas:**
- ❌ "Hashing puts keys in buckets" is junior-level. Panel will dig.
- The Java 8 tree-bucket change is the marker question.
- TREEIFY_THRESHOLD = 8, UNTREEIFY_THRESHOLD = 6.

**Zinger:** *"Java 8 added the tree-bucket conversion specifically to defend against hash-flooding attacks."*

---

## Q18. equals/hashCode contract — what breaks?

**Clean panel shape:**
> "Two rules. One: if two objects are equal, their hash codes **must** be equal. Two: the reverse isn't required — equal hash codes don't imply equal objects, collisions are fine. **If you override `equals` without `hashCode`** — the most common bug — two equal objects land in different HashMap buckets. `map.get()` returns null even though the entry is there. `HashSet.contains` returns false. Silent data loss, no exception. `equals` must also be reflexive, symmetric, transitive, consistent, and `a.equals(null)` is always false. Modern Java: use `Objects.equals` and `Objects.hash` to implement both, or just use **records** which generate both correctly from the canonical components."

**Gotchas:**
- ❌ Returning a constant from `hashCode()` is legal but degrades HashMap to O(n)/O(log n).
- Symmetry trap: be careful with `equals` across inheritance — Effective Java Item 10.

**Zinger:** *"Records give you correct `equals` and `hashCode` for free — that's why we use records for DTOs."*

---

## Q19. ConcurrentHashMap vs Collections.synchronizedMap vs Hashtable.

**Clean panel shape:**
> "Three options. **Hashtable** is legacy from Java 1.0 — one lock on the whole table, every method `synchronized`, never use in new code. **`Collections.synchronizedMap`** is the same idea — single lock around a HashMap — fine for low-contention code, but iteration requires the caller to `synchronized` block externally to avoid `ConcurrentModificationException`. **`ConcurrentHashMap`** is the modern default — Java 8 uses CAS plus per-bin synchronization, so reads are completely lock-free and writes only contend on the bucket being written. Much higher throughput. Trade-offs: iterators are **weakly consistent** (no `ConcurrentModificationException`, but you may see post-creation writes), `size()` is approximate under contention, and **null keys and values are forbidden** — because `get()` returning null would be ambiguous in concurrent code."

**Gotchas:**
- Drill miss: didn't know this. Memorize it cold.
- Java 7 ConcurrentHashMap = segments (16 default). Java 8 = CAS + per-bin sync.

**Zinger:** *"ConcurrentHashMap forbids null keys/values because `get()` returning null would be ambiguous — was it absent, or was null inserted?"*

---

## Q20. volatile vs synchronized vs AtomicInteger.

**Clean panel shape:**
> "Three different things often confused. **`volatile`** gives visibility and happens-before ordering — writes flush to main memory, reads come from main memory, no CPU-cache staleness. It does **NOT** make compound operations atomic: `volatile int counter; counter++` still has a race because the increment is a read-modify-write sequence. Use `volatile` for one-writer-many-readers flags, or double-checked locking. **`AtomicInteger`** uses CAS — compare-and-swap hardware instructions — so `incrementAndGet()` is atomic and lock-free. Use it for counters and single-variable atomic updates. **`synchronized`** provides mutual exclusion plus visibility — only one thread holds the monitor — use it when you need to atomically update multiple related fields together, or when the logic is too complex for a single CAS."

**Decision tree:**
```
Need to atomically update MULTIPLE variables together?
├─ YES → synchronized (or ReentrantLock)
└─ NO → Single-variable read-modify-write?
         ├─ YES → AtomicInteger / AtomicReference
         └─ NO → Flag (one writer, many readers)?
                  └─ YES → volatile
```

**Gotchas:**
- ❌ **CRITICAL:** Don't say "volatile makes increment atomic." It doesn't. AtomicInteger does.
- ❌ Don't say "AtomicInteger is for non-thread-safe contexts." It's FOR multi-threaded contexts.

**Zinger:** *"`volatile counter++` is the classic bug — visibility without atomicity. Use `AtomicInteger.incrementAndGet()`."*

---

## Q21 (bonus). Checked vs unchecked exceptions.

**Clean panel shape:**
> "Checked extends `Exception` (not `RuntimeException`); compiler enforces handling — try-catch or `throws`. Unchecked extends `RuntimeException`; no enforcement. Design rule: **checked for recoverable conditions** (file not found, network down — caller might handle it); **unchecked for programmer errors** (null deref, bad argument — that's a bug, don't force callers to catch your bugs). Modern Java leans heavily unchecked — checked exceptions don't compose with lambdas, streams, or `CompletableFuture`, and they force boilerplate `throws` declarations up the call stack. **Spring's `@Repository` translates JDBC's checked `SQLException` to unchecked `DataAccessException` precisely for this reason** — so business code stays clean. Use **try-with-resources** for `AutoCloseable` cleanup — replaces the old nested finally blocks."

**Gotchas:**
- ❌ Don't say "caught at compile time." Exceptions are caught at runtime; the compiler **enforces handling** at compile time. Word matters.

**Zinger:** *"Spring's `@Repository` exception translation is exactly the modern unchecked pattern — turn checked persistence exceptions into unchecked `DataAccessException` so service code stays clean."* (Ties back to Spring Core Q5.)

---

# BONUS — MongoDB on the Resume Bullet

Resume reads: *"Implemented a MongoDB database for flexible data storage and managed state flow within the React application using Redux."*

**The honest reframe (memorize this — same story every time):**
> "In the Okta SSO migration across 30+ microservices, user profiles are stored in MongoDB. I worked on the profile collection — defining the document schema for federated identity attributes, mapping Okta user IDs to internal IDs, and the Spring Data MongoDB repository layer that the resource servers hit during token validation. The React/Redux side of that bullet was minor — my main contribution was the backend integration."

**Why MongoDB for user profiles (be ready to defend):**
> "Profile attributes evolve — different user types have different fields, and the set grows over time. Mongo's flexible schema let us add new attributes without migrations. Reads are almost always 'fetch by user ID' — Mongo's key-based lookups are fast, no joins needed. We didn't need relational queries across profiles. Audit and compliance went to a separate event log."

**If pushed on hands-on depth:**
> "I haven't written Mongo queries in production beyond the Spring Data repository methods — that wasn't my piece of the project. Conceptually I understand the model: document store, BSON, flexible schema, embed-vs-reference design, indexes are critical (compound indexes are order-sensitive). I'd be comfortable picking up deeper Mongo work if it became part of my role."

**Code shape to know:**
```java
@Document(collection = "user_profiles")
public class UserProfile {
    @Id String oktaUserId;
    @Indexed(unique = true) String internalUserId;
    String email;
    Set<String> roles;
    Map<String, Object> attributes;
    Instant updatedAt;
}

public interface UserProfileRepository
        extends MongoRepository<UserProfile, String> {
    Optional<UserProfile> findByInternalUserId(String id);
}
```

**Topics to be ready for:**
1. **Embed vs reference** — embed when read together and bounded (order line-items). Reference when large, shared, or unbounded.
2. **Transactions** — single-document updates are atomic by default; multi-doc transactions added in Mongo 4.0+ but avoided by design.
3. **Indexes** — single-field, compound (order-sensitive), text, TTL, geospatial. Speed reads, slow writes.

---

# Drill Verdict Recap — Where to Lock In Before the Panel

| Topic        | Strength    | Highest-risk gotcha                                                              |
| ------------ | ----------- | -------------------------------------------------------------------------------- |
| Spring Core  | Solid       | `@Service` ≠ `@Transactional`. Bean lifecycle order.                             |
| Spring Boot  | OK          | Profile precedence (command-line > env > JVM > profile > default).               |
| REST         | OK on basics | `synchronized` is WRONG for distributed concurrency — use optimistic + ETag.     |
| Core Java    | **Weakest** | HashMap depth, volatile vs Atomic confusion, ConcurrentHashMap defaults.         |

**Three sentences to say aloud one more time before the panel:**
1. *"HashMap is an array of nodes — Java 8 converts a bucket to a Red-Black tree when it exceeds 8 entries. O(n) → O(log n)."*
2. *"`volatile` is visibility only — not atomic. `AtomicInteger` uses CAS for lock-free atomic compound ops. `synchronized` is mutex + visibility, use for multi-field updates."*
3. *"`@Service` is decoration. `@Transactional` is behavior. Never conflate them."*

---

# Recovery phrases (when you freeze)

- *"I haven't worked with that specific feature, but my understanding is..."*
- *"I don't know that one cold, but I'd approach it by..."*
- *"Let me think through this — [pause] — I'd start with..."*
- *"That's an area I haven't gone deep on. Conceptually I know [X]. Happy to walk through what I do know."*

Honest scope-limiting > bluff. Every time.

---

# Real strengths to lean into (when you have a choice)

- 30+ microservice Okta SSO migration
- 60% API latency cut with EHCache/Hazelcast at Evernorth
- Mastercard MDES event-driven payments
- Payments / healthcare domain depth

When a question has any opening for a real-world example, anchor to one of these. They are your differentiation.
