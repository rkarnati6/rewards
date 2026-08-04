# Spring Boot & RESTful Services — Interview Questions

A bank of questions you should be able to answer cold. Organized so you can walk top-to-bottom in a study session, or jump to a section when you hit a specific topic.

Each question has a **short, interview-ready answer** in 1–6 sentences and, where relevant, a code snippet you can sketch on a whiteboard.

---

## Sections

1. [Core Java warm-ups](#1-core-java-warm-ups)
2. [Spring fundamentals](#2-spring-fundamentals)
3. [Spring Boot](#3-spring-boot)
4. [Spring MVC / Web layer](#4-spring-mvc--web-layer)
5. [Spring Data JPA / Hibernate](#5-spring-data-jpa--hibernate)
6. [Transactions](#6-transactions)
7. [Spring AOP](#7-spring-aop)
8. [Spring Security](#8-spring-security)
9. [Testing](#9-testing)
10. [REST API design](#10-rest-api-design)
11. [HTTP, status codes, headers](#11-http-status-codes-headers)
12. [API security](#12-api-security)
13. [Production / observability](#13-production--observability)
14. [Microservices and Spring Cloud](#14-microservices-and-spring-cloud)
15. [Behavioral / "tell me about a project"](#15-behavioral--tell-me-about-a-project)
16. [Whiteboard / hands-on prompts](#16-whiteboard--hands-on-prompts)

---

## 1. Core Java warm-ups

**Q1. What's new in Java 21 that you actually use?**
Records (final immutable data classes), pattern matching for `switch`, sealed classes, virtual threads (`Thread.startVirtualThread(...)`, `Executors.newVirtualThreadPerTaskExecutor()`), text blocks, and `var` for local-variable type inference.

**Q2. Why `BigDecimal` over `double` for money?**
`double` uses IEEE 754 binary floating-point and can't represent values like `0.1` exactly — `0.1 + 0.2 = 0.30000000000000004`. `BigDecimal` represents arbitrary-precision decimals. For currency you must use `BigDecimal` (or store integer cents).

**Q3. `==` vs `.equals` for `Integer`?**
`==` compares references; `.equals` compares values. The autoboxing cache (-128..127) means small `Integer` literals can be `==`-equal but it's not safe to rely on. Always use `.equals` for object equality.

**Q4. `String` immutability — why does it matter?**
Strings are safe to share across threads, can be used as `HashMap` keys without surprise mutations, and the JVM can intern them for memory efficiency. It's also a security property — a string passed into an API can't be modified by the receiver.

**Q5. Checked vs. unchecked exceptions?**
Checked extend `Exception`; the compiler forces you to declare or handle them. Unchecked extend `RuntimeException`; no compiler enforcement. Modern Spring/JPA exceptions are unchecked because checked exceptions force boilerplate up the call stack. Use unchecked for programmer errors (`IllegalArgumentException`) and recoverable conditions in services; reserve checked for narrow library boundaries.

**Q6. `HashMap` vs `ConcurrentHashMap` vs `Hashtable`?**
- `HashMap` — not thread-safe, fastest single-threaded.
- `Hashtable` — legacy, fully synchronized on every method, slow.
- `ConcurrentHashMap` — segmented locking (Java 7) or CAS + node locks (Java 8+), thread-safe, scales.
For new code, never `Hashtable`.

**Q7. Stream `map` vs `flatMap`?**
`map` transforms each element 1→1. `flatMap` transforms each element to a stream and concatenates the streams (1→many flattened to one stream).

**Q8. What is a virtual thread?**
A user-mode thread scheduled by the JVM onto a small pool of carrier OS threads. Cheap to create (millions concurrently), excellent for blocking I/O, but **not** a magic CPU speedup. Enable in Spring Boot 3.2+ with `spring.threads.virtual.enabled=true`.

---

## 2. Spring fundamentals

**Q9. What is Inversion of Control (IoC)?**
Instead of *your* code creating its dependencies, the framework creates them and gives them to your code. Spring's IoC container wires beans together based on configuration.

**Q10. What is Dependency Injection (DI), and which form is best?**
DI is the practical mechanism for IoC: dependencies are passed to an object (constructor, setter, field). **Constructor injection** is best because it makes dependencies `final`, exposes the dependency list, fails fast on circular deps, and is testable without Spring.

**Q11. `@Component` vs `@Service` vs `@Repository` vs `@Controller`?**
Functionally all four register a bean. They convey *intent* (which layer the bean lives in). `@Repository` additionally enables JPA exception translation — converting persistence-provider exceptions to Spring's `DataAccessException` hierarchy.

**Q12. `BeanFactory` vs `ApplicationContext`?**
`BeanFactory` is the bare-bones IoC container, lazy by default. `ApplicationContext` extends it with eager singleton instantiation, internationalization, event publishing, and integration with the rest of Spring. Use `ApplicationContext`.

**Q13. Default bean scope? Other scopes?**
Default is **singleton** — one instance per `ApplicationContext`. Other scopes: `prototype` (new instance per lookup), `request`, `session`, `application`, `websocket` (web-aware scopes).

**Q14. Singleton-injecting-prototype trap — how do you fix it?**
A singleton's dependency is resolved once; subsequent lookups return the same instance even if it's `prototype`-scoped. Fix with `ObjectProvider<T>`, `@Lookup` method injection, or `Provider<T>` from JSR-330.

**Q15. What does `@Configuration` do beyond `@Component`?**
Spring proxies `@Configuration` classes. When one `@Bean` method calls another inside the same class, the call is intercepted and the singleton from the container is returned — not a new instance. `@Component` classes don't get this treatment.

**Q16. Bean lifecycle in order?**
Instantiate → populate dependencies → `*Aware` callbacks → `BeanPostProcessor.postProcessBeforeInitialization` → `@PostConstruct`/`InitializingBean.afterPropertiesSet`/`init-method` → `BeanPostProcessor.postProcessAfterInitialization` (proxies created here) → bean ready. On shutdown: `@PreDestroy`/`DisposableBean.destroy`/`destroy-method`.

**Q17. How do you resolve a bean ambiguity (multiple beans of the same type)?**
Either `@Primary` on one of them, or `@Qualifier("name")` on the injection point.

**Q18. What is a `BeanPostProcessor`?**
A hook that lets you wrap or modify beans after construction. Spring uses them internally to create AOP proxies, transactional proxies, and so on. You can write one to apply custom logic to every bean.

**Q19. How does `@Autowired` actually work?**
Spring's `AutowiredAnnotationBeanPostProcessor` finds annotated constructors/setters/fields and resolves dependencies from the container by type, then by qualifier or name if ambiguous.

**Q20. Field injection — why is it discouraged?**
Hides dependencies, can't be `final`, requires reflection in tests (or Spring), and lets the class be constructed in an invalid state. Constructor injection avoids all four.

---

## 3. Spring Boot

**Q21. What does Spring Boot give you that Spring doesn't?**
Auto-configuration, starters with curated transitive deps, an embedded servlet container, `application.properties`/`application.yml`-driven config, Actuator endpoints, and the Spring Boot Maven/Gradle plugin to build a self-contained "fat jar."

**Q22. Explain `@SpringBootApplication`.**
Meta-annotation combining `@SpringBootConfiguration` (a flavor of `@Configuration`), `@EnableAutoConfiguration`, and `@ComponentScan` rooted at the annotated class's package. Putting it on your `main` class is the minimal Spring Boot setup.

**Q23. How does auto-configuration work?**
Spring Boot reads candidate `@Configuration` classes from `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` and applies them only if their `@ConditionalOnClass`, `@ConditionalOnMissingBean`, `@ConditionalOnProperty`, etc. conditions match. That's why adding `spring-boot-starter-data-jpa` "just works": the JPA autoconfig fires only when its dependencies are on the classpath.

**Q24. How do you disable a particular auto-configuration?**
`@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)` or `spring.autoconfigure.exclude=...` in properties.

**Q25. Property resolution order (most-specific wins)?**
Defaults → `application.properties`/`yml` → profile-specific properties → environment variables → JVM system properties → command-line arguments.

**Q26. `@Value` vs `@ConfigurationProperties`?**
`@Value("${foo}")` injects one property at a time. `@ConfigurationProperties(prefix = "foo")` binds an entire tree to a typed object — better for grouped config, validated with `@Validated`, and refactor-friendly.

**Q27. What is a "starter"?**
A meta-dependency: `spring-boot-starter-web` pulls Spring MVC, Jackson, validation, and embedded Tomcat. You add one dep instead of ten and inherit consistent versions from the parent POM.

**Q28. How do you switch the embedded server from Tomcat to Undertow?**
Exclude `spring-boot-starter-tomcat` from `spring-boot-starter-web` and add `spring-boot-starter-undertow`.

**Q29. How do profiles work?**
Activate with `spring.profiles.active=prod`. Beans/config files (`application-prod.yml`) qualified with `@Profile("prod")` are only active when that profile is on. Useful for environment-specific data sources, mock vs real services, etc.

**Q30. What is Spring Boot Actuator?**
A module that exposes operational HTTP endpoints under `/actuator`: `health`, `info`, `metrics`, `prometheus`, `env`, `loggers`, `threaddump`, `heapdump`. In production, you typically expose only `health` and `prometheus` and lock the rest down.

**Q31. How do you create a custom health indicator?**
Implement `HealthIndicator` (or `ReactiveHealthIndicator`):
```java
@Component
public class KafkaHealth implements HealthIndicator {
    public Health health() {
        return ping() ? Health.up().build() : Health.down().withDetail("reason", "no broker").build();
    }
}
```

**Q32. Why `application.yml` over `.properties`?**
Hierarchical structure (less repetition), comments, lists, multi-document profile splits (`---`). Mostly preference — both work.

**Q33. How do you build a runnable Spring Boot jar?**
The `spring-boot-maven-plugin`'s `repackage` goal (default) wraps your jar inside a fat jar with a custom classloader so all dependencies are bundled. `java -jar app.jar` runs it directly.

**Q34. Native image / GraalVM?**
Spring Boot 3 ships AOT processing that lets you build a GraalVM native image with `mvn -Pnative native:compile` (after `spring-boot-starter-parent` and the `native-maven-plugin`). Faster startup, lower memory, fewer dynamic features.

---

## 4. Spring MVC / Web layer

**Q35. What is `DispatcherServlet`?**
The "front controller" — a single servlet that intercepts every request, finds a matching `@Controller` method via `HandlerMapping`, invokes it via `HandlerAdapter`, runs `HttpMessageConverter`s on the return value, and dispatches to a view (or skips view resolution for `@ResponseBody`/`@RestController`).

**Q36. `@RestController` vs `@Controller`?**
`@RestController` = `@Controller` + `@ResponseBody`. With `@RestController`, every method's return value is serialized to the response body via an `HttpMessageConverter` (Jackson by default).

**Q37. `@RequestMapping` vs `@GetMapping`/`@PostMapping`?**
Verb-specific shortcuts. `@GetMapping("/x")` is `@RequestMapping(value = "/x", method = RequestMethod.GET)`. Prefer the shortcuts — they document intent.

**Q38. `@PathVariable` vs `@RequestParam`?**
- `@PathVariable` binds a URL template variable: `/api/customers/{id}`.
- `@RequestParam` binds a query param or form field: `?id=1`.

**Q39. How does Spring deserialize JSON to a Java object?**
The `MappingJackson2HttpMessageConverter` is auto-configured. When a method param is annotated `@RequestBody`, Spring reads the request stream and Jackson maps fields to your DTO/entity by property name.

**Q40. How do you return a non-200 status?**
- `ResponseEntity.status(HttpStatus.CREATED).body(...)`
- `@ResponseStatus(HttpStatus.NO_CONTENT)` on a method
- Throw an exception annotated with `@ResponseStatus`, or handled by `@ExceptionHandler` returning the right status.

**Q41. How do you handle exceptions globally?**
`@RestControllerAdvice` class with `@ExceptionHandler` methods. Each handler maps an exception type to a response (usually a `ProblemDetail`).

**Q42. What is `ProblemDetail`?**
The Spring 6 type implementing **RFC 7807** (now obsoleted by RFC 9457). A standard JSON error format with `type`, `title`, `status`, `detail`, `instance`, plus arbitrary extension fields.

**Q43. `Filter` vs `HandlerInterceptor` vs AOP advice?**
- `Filter` — Servlet-spec, runs before/after `DispatcherServlet`, sees raw request/response.
- `HandlerInterceptor` — runs inside `DispatcherServlet`, sees the matched handler.
- AOP advice — wraps any bean method (services, repositories), not just controller calls.

**Q44. CORS — what is it and how do you configure it?**
Browsers enforce same-origin policy. CORS lets servers permit specific origins via `Access-Control-Allow-*` headers. Configure with `@CrossOrigin`, a `WebMvcConfigurer.addCorsMappings`, or `http.cors(...)` in Spring Security.

**Q45. How does content negotiation work?**
Client sends `Accept: application/json`; Spring picks the matching `HttpMessageConverter`. Methods can advertise `produces = MediaType.APPLICATION_XML_VALUE` to declare which types they emit.

**Q46. How do you bind validation errors to a useful response?**
Annotate the request DTO and add `@Valid`:
```java
public ResponseEntity<...> create(@Valid @RequestBody Req r) { ... }
```
Failed validation throws `MethodArgumentNotValidException`; a global `@ExceptionHandler` collects field errors and returns 400 + `ProblemDetail`.

**Q47. What is `@RequestPart`?**
For `multipart/form-data` requests, like file uploads. Each part can be bound to a `MultipartFile` or a JSON sub-object.

**Q48. Sync vs async controller methods?**
Returning `CompletableFuture<T>`, `DeferredResult<T>`, or `Callable<T>` lets Spring release the servlet thread while the work runs. With Java 21 virtual threads, the gap between sync and async narrows for blocking I/O — virtual threads make plain blocking code scale well.

---

## 5. Spring Data JPA / Hibernate

**Q49. What is JPA?**
A Java spec for object-relational mapping (`jakarta.persistence`). Implementations: Hibernate, EclipseLink. Spring Data JPA layers convenient repositories on top.

**Q50. What does `@Entity` do?**
Marks a class as a managed JPA entity, mapped to a table (default name = class name; override with `@Table`). Requires an `@Id` and a no-arg constructor.

**Q51. Default fetch types?**
- `@OneToMany`, `@ManyToMany` → **LAZY**
- `@ManyToOne`, `@OneToOne` → **EAGER**

Override `@ManyToOne(fetch = FetchType.LAZY)` in most cases — eager fetch on `@ManyToOne` is a frequent source of N+1 surprises and over-fetching.

**Q52. What is the N+1 problem?**
Loading N parent rows triggers N additional queries to load each parent's children (or one related parent each). Fix: `JOIN FETCH` in JPQL, `@EntityGraph` on the repository method, or batch fetching (`hibernate.default_batch_fetch_size`).

**Q53. Spring Data repository hierarchy?**
`Repository` → `CrudRepository` → `PagingAndSortingRepository` → `JpaRepository`. `JpaRepository` adds JPA-specific methods like `flush`, `saveAndFlush`, `deleteAllInBatch`.

**Q54. How does method-name query derivation work?**
Spring Data parses your method name into a query: `findByCustomerIdAndDateBetween` becomes `SELECT * FROM transactions WHERE customer_id = ? AND date BETWEEN ? AND ?`. Keywords: `And`, `Or`, `Between`, `LessThan`, `GreaterThan`, `Like`, `OrderBy`, etc.

**Q55. `@Query` — JPQL vs native SQL?**
JPQL uses entity names: `SELECT t FROM Transaction t WHERE t.amount > ?1`. Native uses table names and dialect-specific SQL: `nativeQuery = true`.

**Q56. What does `@Modifying` do?**
Marks an `@Query` as DML (UPDATE/DELETE/INSERT). Required for `@Query` writes; usually paired with `@Transactional`.

**Q57. `save` vs `persist` vs `merge`?**
JPA: `persist` makes a new entity managed; `merge` copies a detached entity into the persistence context. Spring Data's `save` calls `persist` if the entity is new (no id, or version unset), else `merge`.

**Q58. What is the JPA persistence context?**
A first-level cache that holds managed entities for a transaction. Changes to managed entities are detected at flush time and turned into SQL. Closes when the transaction ends.

**Q59. How do you avoid `LazyInitializationException`?**
The exception means you tried to read a lazy association after the persistence context closed. Fixes: fetch what you need inside the transactional service (`JOIN FETCH`, `@EntityGraph`), or map to DTOs before returning.

**Q60. What is `@Version` for?**
Optimistic locking. Hibernate adds the version to the `WHERE` clause on UPDATE; if 0 rows are affected, it throws `OptimisticLockException`. Used to safely handle concurrent updates.

**Q61. How do you do auditing — created/modified timestamps?**
Spring Data's `@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy` plus `@EntityListeners(AuditingEntityListener.class)` and `@EnableJpaAuditing`. Provide an `AuditorAware<String>` bean to populate `*By` from `SecurityContext`.

**Q62. Pagination?**
Repository method takes `Pageable`, returns `Page<T>`:
```java
Page<Customer> findAll(Pageable p);
PageRequest.of(0, 20, Sort.by("name").ascending());
```

**Q63. Should you use Spring Data Specifications/Criteria API?**
For dynamic, programmatic queries (e.g., a search endpoint with optional filters), yes. They're verbose but type-safe. For small fixed queries, method-name derivation or `@Query` is shorter.

**Q64. Connection pooling — what does Spring Boot use by default?**
HikariCP. Tune with `spring.datasource.hikari.*` — `maximum-pool-size`, `connection-timeout`, `idle-timeout`, `max-lifetime`.

---

## 6. Transactions

**Q65. What does `@Transactional` actually do?**
Spring wraps the bean in a proxy. On the proxied method, it asks a `PlatformTransactionManager` (e.g., `JpaTransactionManager`) to begin a transaction, runs the method, then commits — or rolls back on `RuntimeException`/`Error`.

**Q66. `@Transactional(readOnly = true)` — what's the effect?**
Hibernate skips dirty checking for managed entities (small performance win). The DB driver may use a read-only connection or set the connection's transaction characteristics. Useful as a class-level default on read-only services.

**Q67. Default rollback behavior?**
Rollback on unchecked exceptions (`RuntimeException`/`Error`); commit on checked exceptions. Override with `rollbackFor = SomeCheckedException.class` or `noRollbackFor`.

**Q68. Propagation levels?**
`REQUIRED` (default — join existing or start new), `REQUIRES_NEW` (suspend current, start fresh), `NESTED` (savepoint inside existing), `MANDATORY`, `NEVER`, `SUPPORTS`, `NOT_SUPPORTED`.

**Q69. Isolation levels?**
SQL standard: `READ_UNCOMMITTED`, `READ_COMMITTED` (typical default), `REPEATABLE_READ`, `SERIALIZABLE`. Each prevents specific anomalies (dirty reads, non-repeatable reads, phantom reads). Postgres default is `READ_COMMITTED`.

**Q70. The "self-invocation" gotcha?**
`@Transactional` is implemented via a proxy. Calling `this.transactionalMethod()` inside the same class **bypasses** the proxy — no transaction starts. Fix: extract to a different bean, or self-inject the bean (`@Autowired @Lazy Self self`).

**Q71. `@Transactional` on a `private` method?**
Doesn't work — proxies only intercept `public` methods (CGLIB) and interface methods (JDK proxy). Make it `public`.

---

## 7. Spring AOP

**Q72. What is AOP?**
Aspect-Oriented Programming — a way to apply cross-cutting concerns (logging, auth, transactions) without scattering them in every method. You write an *aspect* whose *advice* runs at *join points* matched by *pointcuts*.

**Q73. JDK proxies vs CGLIB proxies?**
JDK dynamic proxies wrap interfaces — the proxy *implements* the same interfaces. CGLIB subclasses the target class (so `final` methods/classes can't be proxied). Spring chooses based on whether the target has interfaces; force CGLIB with `@EnableAspectJAutoProxy(proxyTargetClass = true)`.

**Q74. Why does `@Transactional` not work on a self-call?**
Because AOP proxies sit between *callers* and the target. A `this.method()` call doesn't go through the proxy.

**Q75. Advice types?**
`@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`, `@Around`. `@Around` is the most powerful — it wraps the join point and can short-circuit, modify args, or modify the return value.

**Q76. Built-in Spring AOP examples?**
`@Transactional`, `@Async`, `@Cacheable`, `@PreAuthorize`, `@Validated` — all implemented via AOP advice on proxies.

---

## 8. Spring Security

**Q77. Mental model in one paragraph?**
A chain of servlet filters (`SecurityFilterChain`) intercepts every request. The chain authenticates the user (form, basic, JWT, OAuth2), populates a `SecurityContext`, then authorizes the request against rules declared in the config or via method-level annotations.

**Q78. Authentication vs authorization?**
Authentication = who you are. Authorization = what you can do. Always do them in that order.

**Q79. JWT — pros and cons for API auth?**
Pros: stateless, easy to scale horizontally, contains user/scope info. Cons: can't be revoked easily (workaround: short expiry + a denylist), enlarges every request, signing keys must be rotated carefully.

**Q80. CSRF — when do you need it?**
For browser apps using cookie-based authentication. For stateless APIs called with `Authorization: Bearer ...`, you can disable CSRF — the attack vector (the browser auto-attaching cookies) doesn't apply.

**Q81. How do you do method-level security?**
`@EnableMethodSecurity` + `@PreAuthorize("hasRole('ADMIN')")` (pre-invocation), `@PostAuthorize("returnObject.owner == authentication.name")` (post), `@Secured("ROLE_ADMIN")` (older).

**Q82. Password hashing?**
`BCryptPasswordEncoder` (or Argon2). Never store plaintext passwords. Spring Security's `DelegatingPasswordEncoder` lets you migrate algorithms over time using a `{prefix}` in the stored hash.

**Q83. How do you secure an actuator?**
Expose only required endpoints (`management.endpoints.web.exposure.include=health,prometheus`), put them on a separate management port (`management.server.port`) accessible only from your VPC, or require `ROLE_ACTUATOR` in your security config.

---

## 9. Testing

**Q84. Pyramid of tests in a Spring app?**
Many fast unit tests (POJOs, no Spring) → fewer slice tests (`@WebMvcTest`, `@DataJpaTest`) → a few integration tests (`@SpringBootTest`) → very few E2E.

**Q85. `@SpringBootTest` vs `@WebMvcTest` vs `@DataJpaTest`?**
- `@SpringBootTest` — full app context, slow, realistic.
- `@WebMvcTest(MyController.class)` — only web layer; service deps need `@MockBean`.
- `@DataJpaTest` — only JPA + an embedded DB; transactions roll back per test.

**Q86. `@MockBean` vs `@Mock`?**
`@Mock` is plain Mockito — used in non-Spring unit tests (with `@ExtendWith(MockitoExtension.class)`). `@MockBean` replaces a bean in the Spring context with a Mockito mock — used inside Spring tests like `@WebMvcTest`.

**Q87. How do you test JSON serialization?**
`@JsonTest` slice + `JacksonTester<T>` to assert `tester.write(obj).getJson()` matches an expected JSON file.

**Q88. Real database in tests?**
Testcontainers — `@Testcontainers` + `@Container` runs Postgres/Mongo/Kafka in Docker for the test. Use `@DynamicPropertySource` to wire `spring.datasource.url` to the container's JDBC URL.

**Q89. How do you test exception handlers?**
`MockMvc` perform a request that triggers the exception, assert the status and the JSON shape:
```java
mvc.perform(get("/api/rewards/99"))
   .andExpect(status().isNotFound())
   .andExpect(jsonPath("$.detail").value("Customer not found with id: 99"));
```

**Q90. `MockMvc` vs `TestRestTemplate` vs `WebTestClient`?**
- `MockMvc` — calls the controller in-process, no network. Fast.
- `TestRestTemplate` — runs against an actual `@SpringBootTest` server.
- `WebTestClient` — fluent, works for both MVC and reactive WebFlux.

---

## 10. REST API design

**Q91. What does REST mean to you?**
A resource-oriented HTTP+JSON API style: nouns in the URL, verbs as the HTTP method, statelessness, standard status codes, and a uniform interface. Most "REST APIs" are pragmatic — fully HATEOAS APIs are rare.

**Q92. Idempotent vs safe?**
**Safe** = no server state change (`GET`, `HEAD`, `OPTIONS`). **Idempotent** = repeating the call has the same effect as one (`PUT`, `DELETE`). `POST` is neither.

**Q93. PUT vs PATCH?**
`PUT` replaces the entire resource — clients send the complete representation. `PATCH` is a partial update (JSON Patch RFC 6902 or JSON Merge Patch RFC 7396).

**Q94. When do you use 200 vs 201 vs 204?**
- 200 — success with body.
- 201 — created; include `Location` header pointing to the new resource.
- 204 — success with no body (`DELETE`, or `PUT`/`PATCH` with no echo).

**Q95. 400 vs 422?**
Use 400 for malformed input (bad JSON, type errors). 422 for valid input that violates business rules. Document your choice and stay consistent.

**Q96. How do you version an API?**
URI versioning (`/api/v1/...`) is most pragmatic. Header versioning (`Accept-Version: 1`) is cleaner but less visible. Bump the major version only on breaking changes; add fields without bumping.

**Q97. Pagination strategies?**
- Offset/limit (`?page=0&size=20`) — simple, but offsets get expensive at large N.
- Cursor (next-page token) — scales for huge datasets, more complex to implement.
- Always cap `size` to prevent abuse.

**Q98. How do you handle partial failure in bulk operations?**
Don't wrap the whole bulk in one transaction silently — return per-item statuses:
```json
{ "results": [{ "id": 1, "status": "ok" }, { "id": 2, "status": "error", "detail": "..." }] }
```

**Q99. What is HATEOAS, and do you use it?**
Responses carry hypermedia links to related actions (`_links: { self, transactions, ... }`). `spring-hateoas` provides `EntityModel`, `linkTo`. Useful for self-discoverable APIs; most internal CRUD APIs skip it. Pagination links (`first`, `prev`, `next`, `last`) are a common compromise.

**Q100. How do you support idempotent POSTs?**
Accept an `Idempotency-Key` header. Store `(key, response)` for some retention window; on repeat keys, return the cached response without re-executing the operation. Document the header in OpenAPI.

**Q101. How do you design for concurrent updates?**
Versioned entities (`@Version`) + `If-Match` header carrying the ETag. If the version doesn't match on update, return `412 Precondition Failed`.

---

## 11. HTTP, status codes, headers

**Q102. What's the difference between `Cache-Control: private` and `public`?**
`public` means any cache (CDN, browser) can store it. `private` means only the user's browser may cache it; shared caches must not. `no-store` forbids caching entirely.

**Q103. What is an ETag? Strong vs weak?**
A server-generated opaque identifier for a representation. Clients send it in `If-None-Match` for conditional GETs (304 if unchanged) and `If-Match` for conditional updates (412 if mismatched). **Strong** ETags require byte-for-byte equality; **weak** ETags (`W/"..."`) tolerate semantically-equivalent variations.

**Q104. `Authorization` vs `Authentication` headers?**
The HTTP header is `Authorization` (it carries the credentials used for authentication). Common values: `Bearer <token>`, `Basic <base64(user:pass)>`.

**Q105. What does `Content-Disposition: attachment; filename=foo.pdf` do?**
Tells the browser to download instead of inline-render. Used for file downloads.

**Q106. What is `Vary: Accept-Encoding` for?**
Tells caches that the response varies by request `Accept-Encoding` — so a gzip response isn't served to a client that didn't ask for gzip. Without it, caches can serve the wrong representation.

**Q107. What do `X-Content-Type-Options: nosniff` and `Strict-Transport-Security` do?**
- `nosniff` — prevents the browser from guessing a content type (mitigates MIME-confusion attacks).
- `HSTS` — forces the browser to use HTTPS for the domain for the specified `max-age`. With `preload`, the browser ships with the rule baked in.

**Q108. Difference between 401 and 403?**
- **401 Unauthorized** — no credentials or invalid credentials. Include `WWW-Authenticate`.
- **403 Forbidden** — credentials are valid but the user is not allowed to do this action.

**Q109. What does `429 Too Many Requests` look like?**
```http
HTTP/1.1 429 Too Many Requests
Retry-After: 30
RateLimit-Remaining: 0
```

---

## 12. API security

**Q110. How do you protect against IDOR (insecure direct object reference)?**
Authorize the request against the **owner** of the referenced resource, not just the route. `@PreAuthorize("@perm.canRead(#id, authentication)")` or check inside the service.

**Q111. SQL injection in JPA?**
Always use parameter binding — `?` positional or `:name` named — never string concatenation. With JPQL/Spring Data, parameters are bound automatically. With native queries, use `@Param` or positional args.

**Q112. Mass-assignment vulnerability?**
Don't accept arbitrary fields into entities. Use a request DTO that only has the fields the user is allowed to set, then map to the entity inside the service.

**Q113. CORS misconfigurations to avoid?**
- `Access-Control-Allow-Origin: *` with `allowCredentials: true` — browsers reject this combo, but the intent (allowing credentialed cross-origin) is dangerous.
- Allowing private IPs from a public origin.
- Trusting `Origin` blindly.

**Q114. Where do JWT tokens belong?**
Server APIs: `Authorization: Bearer <token>`. Browser apps: ideally `HttpOnly; Secure; SameSite=Strict` cookies (not `localStorage`, which is XSS-readable). Mobile: a secure keystore.

**Q115. What is OAuth2 in one sentence?**
A delegated-authorization protocol — a user lets a client app act on their behalf at a resource server, mediated by an authorization server that issues access tokens.

**Q116. OAuth2 flows worth knowing?**
- **Authorization Code + PKCE** — public clients (SPAs, mobile).
- **Client Credentials** — service-to-service.
- **Resource Owner Password** — legacy, avoid.
- **Refresh Token** — extending access without re-auth.

---

## 13. Production / observability

**Q117. How do you make an endpoint cacheable?**
Set `Cache-Control: max-age=...` and an `ETag`. Add `ShallowEtagHeaderFilter` for automatic ETag generation, or compute a strong ETag from a version column.

**Q118. How do you correlate logs across services?**
Generate a request ID at the edge (or accept it from `X-Request-Id`), put it in MDC, log every event with it, and propagate it to downstream service calls. With OpenTelemetry, the W3C `traceparent` header gives you a real distributed trace.

**Q119. What metrics do you watch for an HTTP service?**
- **RED**: Rate (requests/sec), Errors (% non-2xx), Duration (p50/p95/p99 latency).
- **USE**: Utilization, Saturation, Errors (host/JVM resources).
- DB pool metrics: active/idle connections, wait time.
- Business KPIs (e.g., conversions, signup rate).

**Q120. Spring Boot metrics — how do you expose Prometheus?**
Add `micrometer-registry-prometheus`, expose `prometheus` actuator endpoint, scrape from Prometheus. Spring auto-instruments Tomcat, JVM, Hikari, JDBC, HTTP via Micrometer.

**Q121. Resilience4j patterns?**
Retry, CircuitBreaker, RateLimiter, Bulkhead, TimeLimiter — each has an annotation (`@Retry(name = "x")`) plus YAML config. Compose with `@CircuitBreaker(name="...", fallbackMethod="...")`.

**Q122. Graceful shutdown?**
`server.shutdown=graceful` plus `spring.lifecycle.timeout-per-shutdown-phase=30s`. Tomcat stops accepting new requests, lets in-flight ones finish, then closes. Pair with the orchestrator's `preStop` hook.

**Q123. How do you deploy a Spring Boot app?**
Build with `mvn package`, container-ize with a Dockerfile (or `spring-boot:build-image`), publish to a registry, deploy via Helm/Kubernetes manifests/Argo CD. Health and readiness probes hit `/actuator/health/liveness` and `/actuator/health/readiness`.

**Q124. Health probe endpoints?**
- **Liveness** — should the orchestrator restart this pod? (Use sparingly; only for unrecoverable internal state.)
- **Readiness** — is the pod ready to receive traffic? (Toggles in/out of load balancer.)

Spring Boot 2.3+ exposes both at `/actuator/health/liveness` and `/actuator/health/readiness`.

---

## 14. Microservices and Spring Cloud

**Q125. Monolith vs microservices — when to choose?**
Start with a modular monolith. Move to microservices when you need independent deploy cadence, language/runtime diversity, or different scaling profiles for different domains. Microservices add operational cost: networking, observability, data consistency.

**Q126. How do services talk?**
Synchronously via HTTP/gRPC; asynchronously via messaging (Kafka, RabbitMQ, SNS/SQS). Use async for events that don't require an immediate response — it decouples failure domains.

**Q127. How do you do service discovery?**
- **Kubernetes** — DNS via Service objects (`http://my-service.namespace.svc.cluster.local`).
- **Consul / Eureka** — explicit service registry (older / on-prem).
- Spring Cloud LoadBalancer for client-side load balancing.

**Q128. How do you call another service from Spring?**
Modern: `RestClient` (Spring Framework 6.1+). Older: `RestTemplate` (deprecated for new code) or `WebClient` (reactive). Or declarative — Spring Cloud OpenFeign:
```java
@FeignClient(name = "customers")
public interface CustomerClient { @GetMapping("/api/customers/{id}") CustomerDto get(@PathVariable Long id); }
```

**Q129. Distributed transactions?**
Don't use 2PC across services. Use the **Saga pattern**: each service does its piece and emits an event. Compensating transactions undo on failure. Tools: Axon, Camunda, or hand-rolled with Kafka.

**Q130. How do you do API versioning across many services?**
- Backward-compatible additions (new fields ok).
- Major-version routes for breaking changes.
- Schema registry for events (Avro/Protobuf), with compatibility rules enforced.

---

## 15. Behavioral / "tell me about a project"

These are open-ended; rehearse a 60–90 second answer for each.

**Q131. Walk me through a recent project.**
Use the elevator pitch from the project explanation doc: stack, problem, architecture, your contribution, outcome. Keep it crisp and lead with business value.

**Q132. The hardest bug you debugged?**
Pick one with: (a) a non-obvious cause (race condition, N+1, classloader, timezone, encoding), (b) a structured debugging approach (read the logs / repro / hypothesis / verify), (c) a clean fix and a preventive measure.

**Q133. A time you disagreed with a teammate?**
Show technical judgment plus collaboration. Frame the disagreement around tradeoffs (correctness, simplicity, maintainability), explain how you reached a decision (data, prototype, RFC), and acknowledge what the other person was right about.

**Q134. A time you missed a deadline?**
Pick something you actually missed, own the reason (under-estimation, scope creep, dependency), describe what you communicated and how early, what you delivered, and what changed in your process afterward.

**Q135. Why do you want this role?**
Tie it to specifics about the team/product. Avoid generic "I love coding" answers.

---

## 16. Whiteboard / hands-on prompts

You should be able to do each of these in 10–15 minutes on a whiteboard or shared editor.

**P1. Build a simple `GET /users/{id}` endpoint.** Include the controller, service, repository, entity, DTO, and a `@RestControllerAdvice` for `NotFound`.

**P2. Add a `POST /users` endpoint with validation.** Use Bean Validation, return 201 with a `Location` header, and return validation errors as a `ProblemDetail`.

**P3. Add pagination, sorting, and filtering to a list endpoint.** Use `Pageable`, `Sort`, and a `@Query` with optional filters.

**P4. Design the URL structure and verbs for a small domain** (e.g., a blogging platform: posts, comments, authors). Pick the status codes you'd return.

**P5. Implement a `@RestControllerAdvice` that returns RFC 7807 ProblemDetail** for 400/404/409/500.

**P6. Implement an idempotent POST.** Sketch the storage and the response logic.

**P7. Design optimistic locking end-to-end.** `@Version` on the entity, `If-Match` from the client, `412` on mismatch.

**P8. Add a `@Cacheable` to a method, then explain when you'd `@CacheEvict`.**

**P9. Configure Spring Security for a stateless JWT-bearer API.** Permit `/actuator/health`, require auth elsewhere, scope-based RBAC on a subset of routes.

**P10. Sketch a Testcontainers-based integration test** for the rewards endpoint against real Postgres.

---

## How to use this list

1. **Read top to bottom once** — flag every question where you can't answer in 30 seconds.
2. **Re-study the corresponding section of the tutorial** for the flagged ones.
3. **Write 1-line answers from memory** for everything you flagged the first day, then again two days later.
4. **For the whiteboard prompts**, code them in an empty file with no IDE help. If you can do P1, P2, P3, and P5 fluently, you'll handle most of what's thrown at you.

Good luck tomorrow.
