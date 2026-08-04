# Retailer Rewards Program — Project Walkthrough

A complete deep-dive of the project to use when you are asked: *"Tell me about a project you've worked on."*

---

## Table of contents

1. [The 60-second elevator pitch](#1-the-60-second-elevator-pitch)
2. [Business problem and rules](#2-business-problem-and-rules)
3. [Tech stack and why](#3-tech-stack-and-why)
4. [High-level architecture](#4-high-level-architecture)
5. [Walkthrough of every layer](#5-walkthrough-of-every-layer)
6. [Key design decisions](#6-key-design-decisions)
7. [Testing strategy](#7-testing-strategy)
8. [Things an interviewer might ask you to extend](#8-things-an-interviewer-might-ask-you-to-extend)
9. [What you would do differently for production](#9-what-you-would-do-differently-for-production)

---

## 1. The 60-second elevator pitch

> "I built a Spring Boot 3.5 REST service on Java 21 that computes monthly and total reward points for retail customers based on their transaction history. The API exposes two endpoints — `GET /api/rewards` for all customers and `GET /api/rewards/{customerId}` for one — and follows a classic three-layer architecture: a thin REST controller, a transactional service that owns the business logic, and a Spring Data JPA repository over an H2 in-memory database. The points calculation is split into its own `PointsCalculator` component so it can be unit-tested in isolation. Errors are surfaced as RFC 7807 `ProblemDetail` responses through a `@RestControllerAdvice`."

That paragraph hits stack, structure, separation of concerns, and modern error handling — exactly what an interviewer wants in 60 seconds.

---

## 2. Business problem and rules

A retailer awards customers points based on **per-transaction purchase amount**:

| Tier | Amount | Points |
|------|--------|--------|
| 1 | $0–$50 | 0 |
| 2 | $50.01–$100 | 1 point per dollar over $50 |
| 3 | $100.01+ | 2 points per dollar over $100 **plus** the 50-point cap from tier 2 |

**Worked example — $120 purchase:**

```
Tier 2 contribution: $50 above $50 cap  → 50 × 1 = 50 points
Tier 3 contribution: $20 above $100      → 20 × 2 = 40 points
                                  Total →           90 points
```

**Output requirement:** for each customer, return the points earned **per month** plus a **total** across the period. Months with no qualifying transactions are simply absent from the list.

---

## 3. Tech stack and why

| Choice | Why |
|---|---|
| **Java 21** | Records (used for DTOs), pattern matching, virtual threads available; LTS |
| **Spring Boot 3.5** | Auto-configuration, embedded Tomcat, starters, production-ready (actuator, etc.) |
| **Spring Data JPA / Hibernate** | Removes boilerplate JDBC; query derivation from method names |
| **H2 in-memory DB** | Zero install; perfect for demo and tests; same JPA dialect story as Postgres for the most part |
| **JUnit 5 + Mockito + AssertJ** | Modern testing stack; AssertJ gives fluent, readable assertions |
| **SpringDoc OpenAPI (Swagger UI)** | Auto-generated API docs at `/swagger-ui.html` |
| **Maven** | Convention-over-configuration; works with the Spring Boot parent POM |

The Spring Boot **parent POM** (`spring-boot-starter-parent`) is what gives every dependency a curated, compatible version — you never have to spell versions out for `spring-boot-starter-*`.

---

## 4. High-level architecture

```
┌─────────────────┐    HTTP/JSON     ┌──────────────────────────────────────┐
│   HTTP Client   │ ───────────────► │       Spring Boot Application        │
│  (curl / UI)    │                  │  ┌────────────────────────────────┐  │
└─────────────────┘ ◄─────────────── │  │  RewardsController (REST)      │  │
                                     │  │     │                          │  │
                                     │  │     ▼                          │  │
                                     │  │  RewardsService (business)     │  │
                                     │  │     │                          │  │
                                     │  │     ├─► PointsCalculator       │  │
                                     │  │     │                          │  │
                                     │  │     ▼                          │  │
                                     │  │  TransactionRepository (JPA)   │  │
                                     │  │     │                          │  │
                                     │  └─────┼──────────────────────────┘  │
                                     │        ▼                             │
                                     │   ┌──────────────┐                   │
                                     │   │  H2 in-mem   │                   │
                                     │   └──────────────┘                   │
                                     └──────────────────────────────────────┘
```

The classic **3-layer (Controller → Service → Repository)** architecture. Each layer has one job and depends only on the layer below it.

### Package structure

```
src/main/java/com/retailer/app/rewards/
├── RewardsApplication.java          # @SpringBootApplication — main()
├── config/
│   └── DataLoader.java              # CommandLineRunner that seeds H2 on startup
├── controller/
│   └── RewardsController.java       # REST endpoints
├── dto/
│   ├── CustomerRewardsResponse.java # response record
│   └── MonthlyRewards.java          # nested record
├── entity/
│   ├── Customer.java                # @Entity
│   └── Transaction.java             # @Entity (ManyToOne → Customer)
├── exception/
│   ├── CustomerNotFoundException.java
│   └── GlobalExceptionHandler.java  # @RestControllerAdvice
├── repository/
│   ├── CustomerRepository.java      # extends JpaRepository
│   └── TransactionRepository.java   # extends JpaRepository + custom @Query
└── service/
    ├── PointsCalculator.java        # @Component — pure function
    └── RewardsService.java          # @Service @Transactional(readOnly=true)
```

---

## 5. Walkthrough of every layer

### 5.1 Entry point — `RewardsApplication.java`

```java
@SpringBootApplication
public class RewardsApplication {
    public static void main(String[] args) {
        SpringApplication.run(RewardsApplication.class, args);
    }
}
```

`@SpringBootApplication` is a meta-annotation combining:
- `@SpringBootConfiguration` — marks the class as a config class.
- `@EnableAutoConfiguration` — turns on Spring Boot's auto-configuration.
- `@ComponentScan` — scans this package and sub-packages for `@Component`, `@Service`, `@Repository`, `@Controller`, `@RestController`, `@Configuration`.

`SpringApplication.run` boots an `ApplicationContext`, scans for beans, and starts the embedded Tomcat on port 8080.

### 5.2 Entities — `Customer.java`, `Transaction.java`

```java
@Entity
@Table(name = "customers")
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    protected Customer() {}                  // JPA needs a no-arg ctor
    public Customer(String name) { ... }
    // getters/setters
}

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false) private BigDecimal amount;
    @Column(nullable = false) private LocalDate date;
    // ctors + getters/setters
}
```

**Why `BigDecimal` and not `double`?** Floating-point can't represent `0.10 + 0.20` exactly; for monetary math you must use `BigDecimal` (or store cents as `long`).

**Why `protected` no-arg constructor?** JPA/Hibernate creates entity instances by reflection and needs a no-arg constructor; making it `protected` discourages application code from using it directly.

**Why `@ManyToOne`?** A customer has many transactions, but a transaction has one customer. The default fetch type for `@ManyToOne` is `EAGER` (worth knowing for an interview).

### 5.3 Repositories

```java
public interface CustomerRepository extends JpaRepository<Customer, Long> {}

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByCustomerIdOrderByDateAsc(Long customerId);

    List<Transaction> findByCustomerIdAndDateBetween(
            Long customerId, LocalDate start, LocalDate end);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.customer "
         + "ORDER BY t.customer.id, t.date")
    List<Transaction> findAllWithCustomer();
}
```

Three things a Spring Data JPA repository gives you for free:
1. **Method-name query derivation** — `findByCustomerIdAndDateBetween` is parsed into a JPQL/SQL query without you writing a body.
2. **CRUD operations** — `save`, `findById`, `findAll`, `delete`, etc., from `JpaRepository`.
3. **Custom JPQL via `@Query`** — when method names get unwieldy or you need joins/fetch hints.

**`JOIN FETCH` solves the N+1 problem.** Without it, listing all transactions and then accessing `t.getCustomer()` for each one would trigger a separate `SELECT * FROM customers WHERE id = ?` per transaction. `JOIN FETCH` eagerly pulls the parent in a **single** SQL query.

### 5.4 Service — `PointsCalculator.java`

```java
@Component
public class PointsCalculator {
    private static final BigDecimal FIRST_TIER  = new BigDecimal("50");
    private static final BigDecimal SECOND_TIER = new BigDecimal("100");

    public int calculate(BigDecimal amount) {
        if (amount == null || amount.compareTo(FIRST_TIER) <= 0) return 0;

        int points = 0;
        if (amount.compareTo(SECOND_TIER) > 0) {
            BigDecimal aboveHundred = amount.subtract(SECOND_TIER);
            points += aboveHundred.intValue() * 2;
        }
        BigDecimal cappedAtHundred = amount.min(SECOND_TIER);
        points += cappedAtHundred.subtract(FIRST_TIER).intValue();

        return points;
    }
}
```

Why this exists as a **separate class**:
- **Single Responsibility** — one job: turn a dollar amount into points.
- **Pure function** — no DB, no I/O, deterministic. Trivially unit-testable.
- **Easy to swap** — if business changes the rules, only this file changes.

### 5.5 Service — `RewardsService.java`

```java
@Service
@Transactional(readOnly = true)
public class RewardsService {
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final PointsCalculator pointsCalculator;

    // constructor injection (no @Autowired needed — single ctor)

    public List<CustomerRewardsResponse> calculateRewardsForAllCustomers() {
        List<Transaction> all = transactionRepository.findAllWithCustomer();

        Map<Customer, List<Transaction>> byCustomer = all.stream()
            .collect(Collectors.groupingBy(Transaction::getCustomer));

        List<Customer> customers = customerRepository.findAll();
        return customers.stream()
            .map(c -> toRewardsResponse(c, byCustomer.getOrDefault(c, List.of())))
            .toList();
    }

    public CustomerRewardsResponse calculateRewardsForCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new CustomerNotFoundException(id));
        List<Transaction> txs = transactionRepository
            .findByCustomerIdOrderByDateAsc(id);
        return toRewardsResponse(customer, txs);
    }

    private List<MonthlyRewards> aggregatePointsByMonth(List<Transaction> txs) {
        Map<YearMonth, Integer> byMonth = txs.stream().collect(
            Collectors.groupingBy(
                t -> YearMonth.from(t.getDate()),
                Collectors.summingInt(t -> pointsCalculator.calculate(t.getAmount()))
            ));
        return byMonth.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(e -> new MonthlyRewards(e.getKey(), e.getValue()))
            .toList();
    }
}
```

Talking points if asked:

- **`@Service`** — semantic stereotype indicating a business-logic bean. Functionally the same as `@Component`, but conveys intent.
- **`@Transactional(readOnly = true)` at class level** — every public method runs in a read-only transaction. For pure reads this lets Hibernate skip dirty-checking and gives the DB driver a hint.
- **Constructor injection** — preferred over field injection because (a) dependencies are immutable (`final`), (b) the bean can't be constructed in an invalid state, (c) it's testable without Spring (just `new RewardsService(mock1, mock2, mock3)`).
- **Streams + `groupingBy`** — clean way to aggregate transactions by `YearMonth` (`java.time` immutable types). The downstream collector `summingInt` reduces each group to a sum of computed points.
- **N+1 avoidance** — the "all customers" path uses `findAllWithCustomer()` (the JOIN FETCH query) so we don't lazy-load the customer per transaction.

### 5.6 Controller — `RewardsController.java`

```java
@RestController
@RequestMapping("/api/rewards")
@Tag(name = "Rewards", description = "Customer reward points...")
public class RewardsController {
    private final RewardsService rewardsService;

    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerRewardsResponse>> getAllRewards() {
        return ResponseEntity.ok(rewardsService.calculateRewardsForAllCustomers());
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerRewardsResponse> getRewardsByCustomerId(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(rewardsService.calculateRewardsForCustomer(customerId));
    }
}
```

Things to point out:

- **`@RestController` = `@Controller` + `@ResponseBody`.** Every method's return value is serialized to the body (Jackson does JSON by default), not resolved as a view name.
- **`@RequestMapping("/api/rewards")` at class level** — common base path, then `@GetMapping` for verbs.
- **`@PathVariable Long customerId`** — Spring binds the URL segment and even converts the type. If you pass `"abc"`, you get a `MethodArgumentTypeMismatchException` — which our `GlobalExceptionHandler` converts into a 400.
- **`ResponseEntity`** — gives you control over status code + headers; you'd use it (or `@ResponseStatus`) when you need to deviate from the default 200 OK.

### 5.7 DTOs — records

```java
public record CustomerRewardsResponse(
        Long customerId,
        String customerName,
        List<MonthlyRewards> monthlyRewards,
        int totalPoints
) {}

public record MonthlyRewards(YearMonth month, int points) {}
```

Records (Java 16+) give you a final, immutable class with `equals`, `hashCode`, `toString`, and component accessors generated by the compiler. **Why DTOs and not entities directly?**

- **Decouples API from DB schema** — you can rename columns without breaking consumers.
- **Avoids accidental lazy-loading** through Jackson serialization.
- **Lets you compose** — e.g., `monthlyRewards` is a derived list, not a column.

### 5.8 Exception handling — `GlobalExceptionHandler.java`

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleCustomerNotFound(CustomerNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String msg = "Invalid value '%s' for parameter '%s'. Expected a numeric ID."
                .formatted(ex.getValue(), ex.getName());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, msg);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }
}
```

`@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody`. It applies across **all** controllers.

`ProblemDetail` (Spring 6 / Boot 3) implements **RFC 7807** — the modern standard error format for HTTP APIs:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Customer not found with id: 99"
}
```

This is a much better answer than "I just throw `ResponseStatusException`" or "I have a custom error map."

### 5.9 Bootstrap data — `DataLoader.java`

`@Component implements CommandLineRunner` — the `run()` method executes once after Spring finishes wiring beans. We use it to insert three customers and ~14 transactions so the API has something to return on first hit.

```java
@Component
public class DataLoader implements CommandLineRunner {
    // ... constructor injection
    @Override public void run(String... args) {
        Customer alice = customerRepository.save(new Customer("Alice Johnson"));
        // ... transactionRepository.save(new Transaction(alice, ...));
    }
}
```

Notes:
- This runs every boot because `spring.jpa.hibernate.ddl-auto=create-drop` wipes the schema each restart.
- For real apps you'd use **Flyway** or **Liquibase** to manage schema and reference data.

### 5.10 Application configuration — `application.properties`

```properties
spring.application.name=rewards
spring.datasource.url=jdbc:h2:mem:rewardsdb
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true
```

- **`ddl-auto=create-drop`** — Hibernate creates the schema at startup and drops it at shutdown. Good for demos. **Never** in production: use Flyway/Liquibase.
- **`spring.h2.console.enabled=true`** — exposes the H2 web console at `/h2-console`. Useful in dev, **never** in production (massive RCE risk).

---

## 6. Key design decisions

| Decision | Rationale | Alternative considered |
|---|---|---|
| `BigDecimal` for amounts | exact decimal math | `double` (precision bugs) / `long` cents (more boilerplate) |
| Records for DTOs | immutability, terseness | Lombok `@Value` (extra dep) |
| Constructor injection | testable, immutable, fail-fast | Field injection with `@Autowired` (harder to test, mutable) |
| `@Transactional(readOnly=true)` | hint to driver and Hibernate | per-method `@Transactional` |
| `JOIN FETCH` for "all customers" | eliminates N+1 | `EntityGraph` (equivalent, also fine) |
| `ProblemDetail` (RFC 7807) | standardized error format | custom `ErrorResponse` POJO (legacy) |
| Separate `PointsCalculator` | SRP, easy to unit-test | inline math in service (less testable) |
| Service-layer `Map`/`Stream` aggregation | clear, in-memory transformation | DB-side `GROUP BY` (faster at scale, less readable) |

---

## 7. Testing strategy

The project has tests at every layer:

| Test class | Scope | Annotations / techniques |
|---|---|---|
| `PointsCalculatorTest` | Unit (no Spring) | Plain JUnit 5, instantiate with `new` |
| `RewardsServiceTest` | Unit with mocked deps | `@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks` |
| `TransactionRepositoryTest` | Slice — JPA only | `@DataJpaTest` (loads only JPA beans + in-mem DB) |
| `RewardsControllerTest` | Slice — web only | `@WebMvcTest`, `MockMvc`, `@MockBean` |
| `RewardsControllerIntegrationTest` | Full app context | `@SpringBootTest`, `TestRestTemplate` or `MockMvc` |

### Spring Boot test slices to know

- **`@SpringBootTest`** — full `ApplicationContext`, slow but realistic. Good for end-to-end tests.
- **`@WebMvcTest`** — only the web layer (controllers, advice, filters). Service beans must be `@MockBean`.
- **`@DataJpaTest`** — only JPA + an embedded DB. Uses transactions that roll back per test.
- **`@RestClientTest`, `@JsonTest`, `@WebFluxTest`** — narrower slices.

### What I'd call out

- **Pyramid shape** — many calculator unit tests, fewer service tests, a few controller tests, one or two end-to-end.
- **AssertJ over Hamcrest** — `assertThat(x).isEqualTo(y)` reads better and has richer fluent matchers.
- **Mockito only at the right layer** — repositories are mocked in service tests, not in repository tests (where we hit the in-memory DB).

---

## 8. Things an interviewer might ask you to extend

Be ready to whiteboard or talk through:

- **Add an endpoint that filters by date range:** `GET /api/rewards/{id}?from=2026-01-01&to=2026-03-31`. Use `@RequestParam` with `@DateTimeFormat(iso = ISO.DATE)` and the existing `findByCustomerIdAndDateBetween`.
- **Add pagination:** `Pageable` parameter on the controller, `Page<T>` from the repository, a JSON envelope `{ content, totalElements, totalPages, number, size }`.
- **Add a `POST /api/transactions`** to create a transaction. Use `@RequestBody`, Bean Validation (`@Valid`, `@NotNull`, `@DecimalMin`), and `@Transactional` (read-write).
- **Add caching** with `@Cacheable("rewards")` on the service method; invalidate via `@CacheEvict` when transactions change.
- **Replace H2 with PostgreSQL** — change `application.properties`, add the `postgresql` driver, switch `ddl-auto` to `validate`, and add Flyway migrations under `db/migration/V1__init.sql`.
- **Secure the API** with Spring Security: a `SecurityFilterChain` bean, JWT or basic auth, role-based `@PreAuthorize`.
- **Idempotency** — if you add `POST`/`PUT`, talk about idempotency keys for safe retries.

---

## 9. What you would do differently for production

If asked "what's missing for production?", these are credible answers:

1. **Real database + migrations** — Postgres with Flyway, `ddl-auto=validate`.
2. **Disable H2 console** in non-dev profiles.
3. **Bean Validation everywhere** — `@Valid` on request bodies, `@Validated` on services.
4. **Authentication / Authorization** — Spring Security with JWT or OAuth2 resource server.
5. **Structured logging + correlation IDs** — MDC, JSON logs, propagate `X-Request-Id`.
6. **Observability** — Spring Boot Actuator (`/actuator/health`, `/actuator/metrics`), Micrometer → Prometheus → Grafana, distributed tracing via OpenTelemetry.
7. **Rate limiting + circuit breakers** — Resilience4j on outbound calls, bucket4j on inbound.
8. **Caching** — `@Cacheable` with Redis for hot reads.
9. **Pagination by default** — never return unbounded lists.
10. **Versioned API** — `/api/v1/rewards`. Plan a deprecation policy.
11. **CI/CD** — GitHub Actions running `mvn verify`, container image build, Trivy scan, deploy to k8s.
12. **Profiles** — `application-dev.properties`, `application-prod.properties`, sensitive config from env vars or a secrets manager.

That list alone is enough material to keep a 30-minute conversation going.

---

## Quick command cheat-sheet (in case they ask you to demo)

```bash
# Build + run all tests
mvn clean test

# Run only a class
mvn test -Dtest=PointsCalculatorTest

# Start the application
mvn spring-boot:run

# Hit the API
curl http://localhost:8080/api/rewards | jq
curl http://localhost:8080/api/rewards/1 | jq

# Swagger UI (browser)
open http://localhost:8080/swagger-ui.html

# H2 console (browser; jdbc:h2:mem:rewardsdb)
open http://localhost:8080/h2-console
```
