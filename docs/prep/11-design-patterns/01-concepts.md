# 11 — Design Patterns: Concepts

## What This Topic Covers
- The patterns most relevant to Spring Boot daily work
- How Spring itself uses them (Template Method, Proxy, Adapter)
- Patterns that come up in microservice design (Saga, Outbox, Circuit Breaker)

Read time: ~25 min.

---

## 1. Creational Patterns

### Singleton
One instance shared. Spring beans default to singleton scope (one per `ApplicationContext`).

In pure Java: best is the **enum singleton** — thread-safe + serialization-safe + reflection-safe.
```java
public enum ConfigService { INSTANCE; }
```

### Factory Method
A method (often in a base class or interface) creates objects, subclasses override to specify type. Spring's `BeanFactory.getBean()` is a factory.

### Builder
Constructing complex immutable objects with many optional parameters.
```java
Customer c = Customer.builder()
    .name("Alice")
    .email("alice@x.com")
    .preferences(Preferences.defaults())
    .build();
```
Avoids telescoping constructors. Lombok's `@Builder` auto-generates one. Records cover the basic case; Builder still wins for many-optional fluent APIs.

---

## 2. Structural Patterns

### Adapter
Wraps an incompatible interface in something callable. Real Evernorth example: bridging the legacy DataPower mainframe service to your modern Spring Boot REST stack.

```java
class DataPowerAdapter {
    private final LegacyDataPowerClient legacy;
    public CustomerInfo getCustomer(Long id) {
        // translate legacy call → modern interface
        return new CustomerInfo(legacy.fetch("/customer/" + id));
    }
}
```

### Decorator
Adds behavior without modifying the original class. `BufferedReader` decorates `Reader`. Spring's `@Transactional` proxy is essentially a decorator (adds tx management).

### Facade
Hides a complex subsystem behind a simpler interface. Most "Service" classes are informally facades — they hide multiple repos, downstream calls, mappers behind one method like `placeOrder()`.

### Proxy
Stand-in object that controls access. Spring AOP creates dynamic proxies for `@Transactional`, `@Async`, `@Cacheable`. Two flavors:
- **JDK Dynamic Proxy** — interface-based (target must implement an interface)
- **CGLIB** — subclass-based (works for concrete classes; default in Spring Boot)

### Proxy vs Decorator — they look similar
- **Decorator**: adds **behavior** (you call it explicitly to get the extra behavior)
- **Proxy**: controls **access** (lazy loading, security, transactions, remote access)

Same shape; different intent.

---

## 3. Behavioral Patterns

### Strategy
Encapsulate an algorithm; swap at runtime. With lambdas, lightweight strategies are just `Function<T,R>` parameters. Senior signal:

```java
@Service
public class PaymentProcessor {
    private final Map<String, PaymentStrategy> strategies;   // injected by Spring

    public Receipt charge(String gateway, PaymentRequest r) {
        return strategies.get(gateway).process(r);
    }
}
```

Spring auto-injects a Map of all `PaymentStrategy` beans keyed by their bean name.

### Template Method
Base class defines the algorithm skeleton; subclasses fill in steps. **Spring is built on this**: `JdbcTemplate`, `RestTemplate`, `JmsTemplate`, `KafkaTemplate` — each owns the boilerplate (connection lifecycle, error handling) and delegates the variable parts.

### Observer
Subscribers register for events. Modern incarnations: `ApplicationEventPublisher` + `@EventListener` (Spring), reactive streams (`Flux`/`Mono`), Kafka topics.

### Chain of Responsibility
Pass a request down a chain until one handler accepts it. Examples: Servlet filter chain, Spring Security filter chain, exception handlers in `@RestControllerAdvice`.

### Command
Encapsulate a request as an object so it can be queued, undone, or logged. Modern incarnations: messaging (Kafka command topic), `Runnable`/`Callable` to executors, CQRS commands.

---

## 4. Enterprise / Cloud Patterns

### Repository (DDD)
Abstracts data access behind a collection-like interface. Spring Data JPA generates implementations from interface signatures.

### DTO (Data Transfer Object)
Flat object passed between layers, especially across network/process boundaries. Decouples API contract from internal entities. Java records are perfect for DTOs.

### Service Layer
Business logic + transactional boundaries. `@Service` is conventionally placed here. Keeps controllers thin.

### Saga (microservices)
Distributed transaction without 2PC. Each service commits locally; on failure, compensating actions roll back.

Two flavors:
- **Choreography**: services react to each other's events. No central coordinator.
- **Orchestration**: a saga manager coordinates steps.

Compensations must be idempotent.

### Outbox Pattern
Solves dual-write problem (DB + message broker). Write business data + event to an outbox table in **the same DB transaction**. A separate poller (or Debezium CDC) publishes outbox rows to Kafka. Guarantees at-least-once event delivery aligned with DB commit.

### CQRS
Command Query Responsibility Segregation. Separate write model from read model. Often paired with event sourcing. Powerful for high-read systems but complex — only worth it when read and write shapes are very different.

### Circuit Breaker (you covered this in topic 5)
Resilience4j's primary pattern. Three states (CLOSED, OPEN, HALF_OPEN).

---

## 5. Spring's Use of Patterns

| Pattern | Where Spring uses it |
|---|---|
| **Singleton** | Default bean scope |
| **Factory** | `BeanFactory.getBean()`, `@Bean` methods |
| **Template Method** | All the `*Template` classes (JdbcTemplate, RestTemplate) |
| **Proxy** | AOP for `@Transactional`, `@Async`, `@Cacheable`, `@PreAuthorize` |
| **Strategy** | `HttpMessageConverter`, `AuthenticationProvider` |
| **Observer** | `ApplicationEventPublisher` + `@EventListener` |
| **Chain of Responsibility** | Spring Security filter chain |
| **Adapter** | `HandlerAdapter` in MVC |
| **Decorator** | `BufferedReader`-style decoration of `WebClient`, `JdbcTemplate` |

When asked "what patterns does Spring use?" — answer: Template Method, Proxy, Strategy, Observer, Chain of Responsibility. With examples from Spring's own code.

---

## 6. The "Patterns I've Used" Question

Don't list 10 — name 3 you've actually applied:

1. **Strategy** — payment processor, content-type handlers, notification senders
2. **Template Method** — Spring's `JdbcTemplate` / `RestTemplate` patterns when wrapping low-level APIs
3. **Adapter** — bridging legacy DataPower at Evernorth

That depth signals senior; listing patterns from a textbook signals junior.

---

Move to `02-qa.md`.
