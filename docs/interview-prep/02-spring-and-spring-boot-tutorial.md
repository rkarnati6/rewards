# Spring & Spring Boot — End-to-End Tutorial

A self-contained tour of every Spring concept that comes up in a Java backend interview. Skim once for breadth; come back to a section when you need depth.

---

## Table of contents

- [Part 1 — Spring Framework foundations](#part-1--spring-framework-foundations)
  - [1.1 What is Spring?](#11-what-is-spring)
  - [1.2 Inversion of Control (IoC) and Dependency Injection (DI)](#12-inversion-of-control-ioc-and-dependency-injection-di)
  - [1.3 The IoC container and the ApplicationContext](#13-the-ioc-container-and-the-applicationcontext)
  - [1.4 Bean lifecycle](#14-bean-lifecycle)
  - [1.5 Bean scopes](#15-bean-scopes)
  - [1.6 Configuration: XML, annotations, Java config](#16-configuration-xml-annotations-java-config)
  - [1.7 Stereotype annotations](#17-stereotype-annotations)
  - [1.8 Profiles](#18-profiles)
  - [1.9 Aspect-Oriented Programming (AOP)](#19-aspect-oriented-programming-aop)
  - [1.10 Spring Expression Language (SpEL)](#110-spring-expression-language-spel)
- [Part 2 — Spring Boot](#part-2--spring-boot)
  - [2.1 What problem does Spring Boot solve?](#21-what-problem-does-spring-boot-solve)
  - [2.2 Starters and the parent POM](#22-starters-and-the-parent-pom)
  - [2.3 `@SpringBootApplication` and auto-configuration](#23-springbootapplication-and-auto-configuration)
  - [2.4 Externalized configuration](#24-externalized-configuration)
  - [2.5 Profiles in Spring Boot](#25-profiles-in-spring-boot)
  - [2.6 Embedded servers](#26-embedded-servers)
  - [2.7 Spring Boot Actuator](#27-spring-boot-actuator)
- [Part 3 — Spring Web (MVC)](#part-3--spring-web-mvc)
  - [3.1 DispatcherServlet and request lifecycle](#31-dispatcherservlet-and-request-lifecycle)
  - [3.2 Common annotations](#32-common-annotations)
  - [3.3 Validation and error handling](#33-validation-and-error-handling)
  - [3.4 Filters vs. interceptors vs. AOP](#34-filters-vs-interceptors-vs-aop)
- [Part 4 — Data: Spring JDBC, JPA, and Spring Data](#part-4--data-spring-jdbc-jpa-and-spring-data)
  - [4.1 JPA core concepts](#41-jpa-core-concepts)
  - [4.2 Spring Data JPA repositories](#42-spring-data-jpa-repositories)
  - [4.3 Transactions](#43-transactions)
  - [4.4 Performance — N+1, fetch types, pagination](#44-performance--n1-fetch-types-pagination)
- [Part 5 — Testing](#part-5--testing)
- [Part 6 — Spring Security](#part-6--spring-security)
- [Part 7 — Reactive (brief)](#part-7--reactive-brief)
- [Part 8 — Cloud-native and Spring Cloud (brief)](#part-8--cloud-native-and-spring-cloud-brief)
- [Cheat sheet of annotations](#cheat-sheet-of-annotations)

---

## Part 1 — Spring Framework foundations

### 1.1 What is Spring?

Spring is an open-source Java framework that organizes your application around **plain Java objects** (POJOs) wired together by an **IoC container**, with cross-cutting concerns (transactions, security, logging) layered on via **AOP**. It is modular: `spring-core`, `spring-context`, `spring-beans`, `spring-aop`, `spring-jdbc`, `spring-orm`, `spring-tx`, `spring-web`, `spring-webmvc`, `spring-test`, etc.

### 1.2 Inversion of Control (IoC) and Dependency Injection (DI)

**IoC** = the framework, not your code, controls object creation and wiring.

**DI** = the most common form of IoC: dependencies are *injected* into an object rather than constructed inside it.

Three injection styles:

| Style | Example | When to use |
|---|---|---|
| **Constructor** (preferred) | `public Foo(Bar bar) { this.bar = bar; }` | Always, unless you have a reason not to. Lets dependencies be `final` and ensures the object is never half-constructed. |
| **Setter** | `@Autowired public void setBar(Bar bar) { ... }` | Optional or reconfigurable dependencies. |
| **Field** | `@Autowired private Bar bar;` | Avoid in production code — hard to test, can't be `final`, hides dependencies. |

**Why constructor injection is the right default:**
- You can declare fields `private final`.
- You can construct the object in tests with `new Foo(mockBar)` — no Spring required.
- Circular-dependency bugs surface at startup as a clear error.
- A class with too many constructor params *advertises* it has too many dependencies (a code smell that field injection hides).

### 1.3 The IoC container and the ApplicationContext

The container holds **beans** — objects whose lifecycle Spring manages. Two interfaces:

- **`BeanFactory`** — basic container. Lazy by default.
- **`ApplicationContext`** — extends `BeanFactory`. Adds events, message resolution, and eager singleton instantiation. **This is what you actually use.**

Common implementations:
- `AnnotationConfigApplicationContext` — for `@Configuration` classes.
- `ClassPathXmlApplicationContext` — for legacy XML config.
- `AnnotationConfigServletWebServerApplicationContext` — used by Spring Boot for embedded web apps.

### 1.4 Bean lifecycle

```
1. Container starts
2. Bean definitions are loaded (from @Configuration/@ComponentScan/XML)
3. For each bean:
   a. Instantiate (constructor)
   b. Populate properties (setter / field injection)
   c. Aware callbacks (BeanNameAware, ApplicationContextAware, ...)
   d. BeanPostProcessor.postProcessBeforeInitialization
   e. @PostConstruct or InitializingBean.afterPropertiesSet or init-method
   f. BeanPostProcessor.postProcessAfterInitialization (proxies created HERE)
4. Bean is ready for use
5. On shutdown:
   g. @PreDestroy or DisposableBean.destroy or destroy-method
```

Two callbacks worth memorizing:
- **`@PostConstruct`** — runs after dependencies are injected. Use for one-time setup.
- **`@PreDestroy`** — runs before the container shuts the bean down. Use to release resources.

### 1.5 Bean scopes

| Scope | Meaning |
|---|---|
| `singleton` (default) | One instance per ApplicationContext |
| `prototype` | A new instance every time the bean is requested |
| `request` (web) | One instance per HTTP request |
| `session` (web) | One instance per HTTP session |
| `application` (web) | One per `ServletContext` |
| `websocket` | One per WebSocket session |

Beware: a singleton holding a reference to a prototype bean only resolves it **once**. To get a fresh prototype each time, inject an `ObjectProvider<T>` or use `@Lookup`.

### 1.6 Configuration: XML, annotations, Java config

Modern Spring strongly prefers **Java config** with annotations.

```java
@Configuration
public class AppConfig {

    @Bean
    public DataSource dataSource() {
        // ...
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource ds) {
        return new JdbcTemplate(ds);
    }
}
```

`@Configuration` classes are themselves beans, and `@Bean` methods declare beans. Spring proxies `@Configuration` classes so calling `dataSource()` from `jdbcTemplate()` returns the singleton instead of a new instance — that's the difference between `@Configuration` (proxied) and `@Component` (not proxied) when both have `@Bean` methods.

### 1.7 Stereotype annotations

All four register a class as a bean. The difference is **semantic intent**:

| Annotation | Use for |
|---|---|
| `@Component` | Generic Spring-managed component |
| `@Service` | Business / service layer |
| `@Repository` | Data-access layer (also adds **JPA exception translation**) |
| `@Controller` / `@RestController` | Web layer |

`@Repository` is special: Spring wraps the bean in an `Exception Translation Post Processor` that converts persistence exceptions (e.g., Hibernate's `JDBCException`) into Spring's `DataAccessException` hierarchy, which is unchecked.

### 1.8 Profiles

Mark beans for selective activation:

```java
@Configuration
@Profile("prod")
public class ProdDataSourceConfig { ... }

@Configuration
@Profile("dev")
public class DevDataSourceConfig { ... }
```

Activate with `spring.profiles.active=prod` (in properties or env var `SPRING_PROFILES_ACTIVE`).

### 1.9 Aspect-Oriented Programming (AOP)

AOP lets you apply *cross-cutting* code (logging, security, transactions, retries, caching) without scattering it through every method.

Core terms:
- **Aspect** — a class with cross-cutting behavior.
- **Join point** — a method call (Spring AOP only supports method execution).
- **Pointcut** — an expression matching join points.
- **Advice** — what to do at the join point: `@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`, `@Around`.
- **Weaving** — combining aspects with target code (Spring AOP does it at runtime via JDK or CGLIB proxies).

Example:

```java
@Aspect
@Component
public class LoggingAspect {
    @Around("execution(* com.example.service..*(..))")
    public Object logTiming(ProceedingJoinPoint pjp) throws Throwable {
        long t = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            log.info("{} took {} ms", pjp.getSignature(),
                (System.nanoTime() - t) / 1_000_000);
        }
    }
}
```

You **already use AOP**: `@Transactional`, `@Async`, `@Cacheable`, `@PreAuthorize` are all implemented as advice on proxies — which is **why those annotations only work on calls that go through the bean reference**, not on `this.`-self-calls inside the same class.

### 1.10 Spring Expression Language (SpEL)

A small expression language usable in annotations:

```java
@Value("#{systemProperties['user.timezone'] ?: 'UTC'}")
private String timeZone;

@Value("${app.batch-size:100}")
private int batchSize;
```

`#{...}` evaluates SpEL; `${...}` resolves a property placeholder.

---

## Part 2 — Spring Boot

### 2.1 What problem does Spring Boot solve?

Plain Spring requires you to:
- Pick versions of every dep (Spring + Hibernate + Jackson + Validator + …) that work together.
- Write `web.xml` (or its programmatic equivalent), wire `DispatcherServlet`, configure the embedded container.
- Write a lot of `@Bean` methods for things every app needs (a `DataSource`, an `EntityManagerFactory`, a `MessageConverter`).

Spring Boot replaces that with **opinionated auto-configuration**: a curated dependency set, a parent POM that pins versions, and `META-INF/spring.factories`-style configurations that fire only when their preconditions are met. You go from "blank Maven project" to "running web app" in five lines of Java.

### 2.2 Starters and the parent POM

A **starter** is a meta-dependency that pulls a coherent set of jars:

| Starter | What it brings |
|---|---|
| `spring-boot-starter-web` | Spring MVC, Jackson, validation, embedded Tomcat |
| `spring-boot-starter-data-jpa` | Spring Data JPA, Hibernate, JDBC connection pool (HikariCP) |
| `spring-boot-starter-security` | Spring Security |
| `spring-boot-starter-test` | JUnit 5, Spring Test, Mockito, AssertJ, Hamcrest |
| `spring-boot-starter-actuator` | Production endpoints |
| `spring-boot-starter-validation` | Hibernate Validator |
| `spring-boot-starter-webflux` | Reactive web stack |
| `spring-boot-starter-mail`, `-amqp`, `-redis`, ... | Self-explanatory |

The **parent POM** (`spring-boot-starter-parent`) provides:
- A managed dependency BOM — versions are inherited, you don't write them.
- Default plugin config (Maven Surefire, Spring Boot Maven Plugin, etc.).
- Default Java compiler settings.

If you can't extend the parent, you can `<dependencyManagement>` import the BOM:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-dependencies</artifactId>
      <version>3.5.13</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

### 2.3 `@SpringBootApplication` and auto-configuration

```java
@SpringBootApplication
public class App {
    public static void main(String[] a) { SpringApplication.run(App.class, a); }
}
```

`@SpringBootApplication` ≡ `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan` (rooted at the annotated class's package).

**Auto-configuration**: Spring Boot loads candidate `@Configuration` classes from `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`. Each is gated by **conditional annotations**:

| Condition | Triggers when |
|---|---|
| `@ConditionalOnClass(SomeClass.class)` | The class is on the classpath |
| `@ConditionalOnMissingBean(X.class)` | No bean of type X is already defined |
| `@ConditionalOnProperty(name = "foo.enabled", havingValue = "true")` | Property is set |
| `@ConditionalOnWebApplication` | App is a web application |
| `@ConditionalOnExpression` | SpEL expression is true |

**Exclude an autoconfig** if it gets in your way:

```java
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
```

**Diagnose** what was auto-configured by enabling the report:

```properties
debug=true
```

…or by hitting `/actuator/conditions` if Actuator is on.

### 2.4 Externalized configuration

Spring Boot resolves configuration from a layered set of sources, in order of increasing priority (later wins):

1. Defaults set in code.
2. `application.properties` / `application.yml` packaged with the app.
3. Profile-specific files (`application-prod.yml`).
4. OS environment variables (`SPRING_DATASOURCE_URL`).
5. JVM system properties (`-Dspring.datasource.url=...`).
6. Command-line args (`--server.port=9090`).

Inject single values:

```java
@Value("${server.port:8080}")
int port;
```

Inject a whole tree as a typed object:

```java
@ConfigurationProperties(prefix = "rewards")
public record RewardsProps(BigDecimal firstTier, BigDecimal secondTier) {}

@SpringBootApplication
@EnableConfigurationProperties(RewardsProps.class)
public class App { ... }
```

…with `application.yml`:

```yaml
rewards:
  first-tier: 50
  second-tier: 100
```

Spring Boot maps `kebab-case`, `camelCase`, and snake-case keys to Java property names.

### 2.5 Profiles in Spring Boot

```yaml
# application.yml
spring:
  profiles:
    active: dev

---
spring:
  config:
    activate:
      on-profile: dev
server:
  port: 8080

---
spring:
  config:
    activate:
      on-profile: prod
server:
  port: 80
```

…or split into `application-dev.yml`, `application-prod.yml`. Activate per environment:

```bash
java -jar app.jar --spring.profiles.active=prod
SPRING_PROFILES_ACTIVE=prod java -jar app.jar
```

### 2.6 Embedded servers

Spring Boot ships with **Tomcat** by default; **Jetty** and **Undertow** are drop-in replacements:

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-web</artifactId>
  <exclusions>
    <exclusion>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-tomcat</artifactId>
    </exclusion>
  </exclusions>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-undertow</artifactId>
</dependency>
```

Configure with `server.*` properties (`server.port`, `server.servlet.context-path`, `server.compression.enabled`, `server.tomcat.threads.max`, etc.).

### 2.7 Spring Boot Actuator

Adds operational HTTP endpoints under `/actuator`:

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Liveness/readiness, DB & dependency checks |
| `/actuator/info` | Build info, git commit |
| `/actuator/metrics` | JVM, HTTP, custom Micrometer metrics |
| `/actuator/prometheus` | Metrics in Prometheus format (with `micrometer-registry-prometheus`) |
| `/actuator/env` | Environment properties (lock down in prod!) |
| `/actuator/loggers` | Read/change log levels at runtime |
| `/actuator/threaddump` | Stack traces of all threads |
| `/actuator/heapdump` | Heap dump (download) |

Enable selectively:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

In production you typically expose only `health`, `info`, and `prometheus` — or expose them on a separate management port behind your VPC.

---

## Part 3 — Spring Web (MVC)

### 3.1 DispatcherServlet and request lifecycle

```
HTTP request
  └─► Servlet container (Tomcat)
       └─► DispatcherServlet (the "front controller")
            ├─► HandlerMapping     : finds the @Controller method matching the URL
            ├─► HandlerAdapter     : invokes the method, resolving args (@PathVariable, @RequestBody, ...)
            ├─► (Method runs) returns a model + view name OR an object
            ├─► ViewResolver       : (skipped for @RestController — the body is serialized directly)
            ├─► HttpMessageConverter: converts the return value to JSON/XML/etc.
            └─► HandlerExceptionResolver / @ControllerAdvice : on exceptions
```

If anywhere in this chain a `Filter` or `HandlerInterceptor` is registered, it sees the request before the controller (filter) or before/after the handler (interceptor).

### 3.2 Common annotations

| Annotation | Meaning |
|---|---|
| `@RestController` | `@Controller` + `@ResponseBody` |
| `@RequestMapping("/api")` | Class- or method-level URL/verb mapping |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping` | Verb-specific shortcuts |
| `@PathVariable` | URL template variable |
| `@RequestParam` | Query string or form param |
| `@RequestHeader` | HTTP header value |
| `@RequestBody` | Deserialize body to a Java object |
| `@ResponseBody` | Serialize return value as the body |
| `@ResponseStatus` | Default HTTP status for the method |
| `@CrossOrigin` | CORS configuration |
| `@RequestAttribute`, `@SessionAttribute`, `@CookieValue` | Bind from various sources |

### 3.3 Validation and error handling

**Bean Validation** (`jakarta.validation`):

```java
public record CreateTransactionReq(
    @NotNull Long customerId,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotNull @PastOrPresent LocalDate date
) {}

@PostMapping
public ResponseEntity<...> create(@Valid @RequestBody CreateTransactionReq req) { ... }
```

If validation fails, Spring throws `MethodArgumentNotValidException`. A `@RestControllerAdvice` translates it to a `ProblemDetail`:

```java
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> Map.of("field", fe.getField(), "msg", fe.getDefaultMessage()))
            .toList());
        return pd;
    }
}
```

`ProblemDetail` (Spring 6+) implements **RFC 7807** with fields `type`, `title`, `status`, `detail`, `instance`, plus arbitrary extensions via `setProperty`.

### 3.4 Filters vs. interceptors vs. AOP

| | Runs at | Sees | Use for |
|---|---|---|---|
| **Servlet `Filter`** | Servlet container, before `DispatcherServlet` | Raw `HttpServletRequest`/`Response` | CORS, logging, auth, gzip, rate limiting |
| **`HandlerInterceptor`** | Inside `DispatcherServlet`, around the controller method | Has access to the matched handler | App-level concerns that need to know which controller method runs |
| **AOP advice (`@Around`)** | Around any bean method | Can intercept service & repo calls too | Cross-cutting business concerns: timing, retries, custom auditing |

Order: **Filter → Interceptor (preHandle) → Controller → Interceptor (postHandle, afterCompletion) → Filter (response side).**

---

## Part 4 — Data: Spring JDBC, JPA, and Spring Data

### 4.1 JPA core concepts

- **`@Entity`** — a class mapped to a table.
- **`EntityManager`** — JPA's "session"; manages persistence context.
- **Persistence context** — first-level cache. Holds *managed* entities; flushes them to the DB on transaction commit.
- **Entity states**: *new* (transient) → *managed* (in context) → *detached* (was managed, context closed) → *removed* (marked for deletion).
- **`flush`** vs. **`commit`** — flush sends pending SQL; commit ends the transaction.
- **Annotations** — `@Id`, `@GeneratedValue`, `@Column`, `@Table`, `@JoinColumn`, `@OneToOne`, `@OneToMany`, `@ManyToOne`, `@ManyToMany`, `@Embedded`, `@Embeddable`, `@MappedSuperclass`.

### 4.2 Spring Data JPA repositories

```java
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // 1. Method-name query derivation
    List<Transaction> findByCustomerIdOrderByDateAsc(Long customerId);
    Optional<Transaction> findFirstByCustomerIdOrderByDateDesc(Long customerId);

    // 2. JPQL via @Query
    @Query("SELECT t FROM Transaction t JOIN FETCH t.customer WHERE t.customer.id = :id")
    List<Transaction> fetchWithCustomer(@Param("id") Long id);

    // 3. Native SQL
    @Query(value = "SELECT * FROM transactions WHERE amount > ?1", nativeQuery = true)
    List<Transaction> bigOnes(BigDecimal threshold);

    // 4. Modifying queries
    @Modifying @Transactional
    @Query("DELETE FROM Transaction t WHERE t.customer.id = :id")
    int deleteByCustomerId(@Param("id") Long id);
}
```

The **repository hierarchy** (each adds methods to the previous):
- `Repository<T, ID>` — marker interface.
- `CrudRepository<T, ID>` — `save`, `findById`, `findAll`, `delete`, `count`.
- `PagingAndSortingRepository<T, ID>` — adds `findAll(Pageable)` and `findAll(Sort)`.
- `JpaRepository<T, ID>` — adds JPA-specific methods (`flush`, `saveAndFlush`, `deleteAllInBatch`).

### 4.3 Transactions

Declarative transaction management via `@Transactional`:

```java
@Service
@Transactional(readOnly = true)
public class RewardsService {

    @Transactional       // override — read/write
    public Transaction create(...) { ... }
}
```

**Propagation** controls behavior when one transactional method calls another:

| Propagation | Behavior |
|---|---|
| `REQUIRED` (default) | Join existing or start new |
| `REQUIRES_NEW` | Suspend existing, always start new |
| `NESTED` | Use savepoint inside existing |
| `MANDATORY` | Must be inside an existing tx, else exception |
| `NEVER` | Must NOT be inside a tx, else exception |
| `SUPPORTS` | Use existing if any, else non-tx |
| `NOT_SUPPORTED` | Suspend existing, run non-tx |

**Isolation** levels mirror SQL's: `READ_UNCOMMITTED`, `READ_COMMITTED` (most common default), `REPEATABLE_READ`, `SERIALIZABLE`.

**Rollback rules**: by default, transactions roll back on `RuntimeException` and `Error`, **commit** on checked exceptions. Override with `@Transactional(rollbackFor = SomeCheckedException.class)`.

**Self-invocation gotcha**: `@Transactional` is implemented via a proxy. `this.someTransactionalMethod()` from within the same class **bypasses** the proxy and the annotation does nothing. To fix: extract the call to a different bean, or self-inject via `ApplicationContext`/`@Lazy Self self`.

### 4.4 Performance — N+1, fetch types, pagination

**N+1**: loading a list of N parents and then triggering a separate child query per parent. Fixes:
- `JOIN FETCH` in a JPQL query.
- `@EntityGraph` on the repository method.
- Set `default_batch_fetch_size` to batch the children.

**Fetch types**:
- `@OneToMany`, `@ManyToMany` — `LAZY` by default.
- `@ManyToOne`, `@OneToOne` — `EAGER` by default. **Override to `LAZY`** in most cases:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "customer_id")
private Customer customer;
```

**Pagination**:

```java
Page<Transaction> page = transactionRepository.findAll(
    PageRequest.of(0, 20, Sort.by("date").descending()));
```

Always paginate user-facing list endpoints; never let an endpoint return an unbounded collection.

---

## Part 5 — Testing

| Annotation | Loads |
|---|---|
| `@SpringBootTest` | Full ApplicationContext (slow, realistic) |
| `@WebMvcTest(MyController.class)` | Web layer only |
| `@DataJpaTest` | JPA + embedded DB only |
| `@RestClientTest` | RestClient/RestTemplate slice |
| `@JsonTest` | Jackson serialization tests |
| `@MockBean` | Replace a bean in the context with a Mockito mock |
| `@SpyBean` | Same, but a spy |

Two example shapes:

**Pure unit (no Spring):**
```java
class PointsCalculatorTest {
    PointsCalculator calc = new PointsCalculator();
    @Test void over100() { assertThat(calc.calculate(new BigDecimal("120"))).isEqualTo(90); }
}
```

**Web slice with `MockMvc`:**
```java
@WebMvcTest(RewardsController.class)
class RewardsControllerTest {
    @Autowired MockMvc mvc;
    @MockBean RewardsService service;

    @Test void getById() throws Exception {
        when(service.calculateRewardsForCustomer(1L)).thenReturn(stub());
        mvc.perform(get("/api/rewards/1"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.totalPoints").value(435));
    }
}
```

**Testcontainers** is the modern choice for "real DB" integration tests:

```java
@SpringBootTest
@Testcontainers
class IntegrationTest {
    @Container static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", db::getJdbcUrl);
        r.add("spring.datasource.username", db::getUsername);
        r.add("spring.datasource.password", db::getPassword);
    }
}
```

---

## Part 6 — Spring Security

The model in one paragraph: a stack of **filters** sits in front of your application. The `SecurityFilterChain` decides which URLs require authentication, how to authenticate (form, basic, JWT, OAuth2), and which roles/authorities are required. After authentication, a `SecurityContext` (thread-local) holds the `Authentication` object — you read it via `SecurityContextHolder.getContext().getAuthentication()`.

Modern (Spring Security 6) lambda DSL:

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http
            .csrf(c -> c.disable())                  // off for stateless APIs
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(a -> a
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
            .sessionManagement(s -> s.sessionCreationPolicy(STATELESS))
            .build();
    }
}
```

Method-level rules:

```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteAll() { ... }

@PreAuthorize("#userId == authentication.principal.userId")
public User profile(Long userId) { ... }
```

For interview purposes, know:
- **Authentication vs. authorization** — *who you are* vs. *what you can do*.
- **Stateless JWT auth** vs. **session cookies** (and the CSRF implications).
- **CORS** is a browser-side mechanism enforced via response headers (`Access-Control-Allow-Origin`).
- **Password hashing** — `BCryptPasswordEncoder` (or Argon2). Never store plaintext.

---

## Part 7 — Reactive (brief)

`spring-boot-starter-webflux` swaps Spring MVC + Servlet for a non-blocking stack on Project Reactor (`Mono<T>`, `Flux<T>`).

```java
@RestController
@RequestMapping("/api/rewards")
public class RewardsController {

    @GetMapping("/{id}")
    public Mono<CustomerRewardsResponse> get(@PathVariable Long id) {
        return rewardsService.calculate(id);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<RewardEvent> stream() { ... }
}
```

Use it when you need to handle **lots of concurrent connections with cheap I/O** (e.g., a streaming gateway). For typical CRUD apps, MVC + Java 21 virtual threads is usually simpler.

---

## Part 8 — Cloud-native and Spring Cloud (brief)

You don't need to memorize Spring Cloud, but recognize the names:
- **Spring Cloud Config** — externalized config server.
- **Spring Cloud Gateway** — API gateway / edge proxy (reactive).
- **Spring Cloud OpenFeign** — declarative HTTP client.
- **Spring Cloud Sleuth / Micrometer Tracing** — distributed tracing.
- **Spring Cloud Stream** — messaging abstraction (Kafka, RabbitMQ).
- **Spring Cloud Kubernetes** — config from ConfigMaps / Secrets.
- **Resilience4j** — retries, circuit breakers, bulkheads, rate limiters.

---

## Cheat sheet of annotations

```
Bootstrap
  @SpringBootApplication
  @EnableAutoConfiguration
  @ComponentScan
  @Configuration

Beans
  @Component @Service @Repository @Controller @RestController
  @Bean
  @Autowired (rarely needed with constructor injection)
  @Qualifier("name")  @Primary
  @Scope("prototype" | "singleton" | "request" | "session")
  @Lazy
  @PostConstruct  @PreDestroy
  @Profile("prod")
  @ConditionalOnProperty / OnClass / OnBean

Config
  @PropertySource
  @Value("${app.foo}")
  @ConfigurationProperties(prefix = "app")
  @EnableConfigurationProperties

Web
  @RequestMapping  @GetMapping  @PostMapping  @PutMapping  @PatchMapping  @DeleteMapping
  @PathVariable  @RequestParam  @RequestHeader  @RequestBody  @ResponseBody
  @ResponseStatus  @CrossOrigin
  @RestControllerAdvice  @ExceptionHandler  @ControllerAdvice
  @InitBinder  @ModelAttribute

Validation
  @Valid  @Validated
  @NotNull @NotBlank @NotEmpty @Size @Min @Max @Email @Pattern
  @DecimalMin @DecimalMax @Positive @Negative
  @Past @Future @PastOrPresent @FutureOrPresent

Data
  @Entity @Table @Id @GeneratedValue @Column @Embedded @Embeddable
  @ManyToOne @OneToMany @ManyToMany @OneToOne @JoinColumn @JoinTable
  @MappedSuperclass @Inheritance @DiscriminatorColumn
  @Query  @Modifying  @Param  @EntityGraph
  @Transactional  @EnableTransactionManagement
  @CreatedDate @LastModifiedDate (Spring Data Auditing)

AOP & Async & Cache
  @EnableAspectJAutoProxy  @Aspect  @Pointcut  @Before @After @Around @AfterReturning @AfterThrowing
  @EnableAsync  @Async
  @EnableScheduling  @Scheduled
  @EnableCaching  @Cacheable  @CachePut  @CacheEvict

Test
  @SpringBootTest  @WebMvcTest  @DataJpaTest  @RestClientTest  @JsonTest
  @MockBean  @SpyBean
  @AutoConfigureMockMvc  @AutoConfigureWebTestClient
  @Testcontainers  @Container  @DynamicPropertySource
  @ActiveProfiles
```

If you can describe what each of those does in one sentence, you're in great shape for the interview.
