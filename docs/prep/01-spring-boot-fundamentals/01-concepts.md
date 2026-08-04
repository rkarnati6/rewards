# 01 — Spring Boot Fundamentals: Concepts

## What This Topic Covers
- What Spring is, what Spring Boot adds on top
- Inversion of Control and Dependency Injection
- Beans and the bean lifecycle
- The `@SpringBootApplication` annotation breakdown
- Auto-configuration (the most-asked Spring Boot internals question)
- Bean scopes
- Why all of this matters in your day-to-day code

Read time: ~45 min. Take it slow. This is the foundation everything else builds on.

---

## 1. Spring vs Spring Boot — What's Actually Different?

**Spring Framework** is the underlying library. It gives you:
- An IoC container (manages object creation and lifecycle)
- Spring MVC (web layer)
- Spring JDBC, Spring Data, Spring Security (other modules)

In pure Spring (pre-Boot), you had to:
- Write tons of XML or Java config
- Manually choose and configure dependencies (Tomcat? Jetty? Which Jackson version?)
- Wire up `DispatcherServlet`, message converters, exception handlers yourself
- Deploy as a WAR to an external Tomcat server

**Spring Boot** sits on top of Spring and adds **opinionated defaults** that make 80% of typical applications work with near-zero configuration:

1. **Auto-configuration** — Boot looks at what's on your classpath. See `tomcat-embed-core.jar`? Auto-configure an embedded Tomcat. See `spring-data-jpa.jar`? Auto-configure a `DataSource`, `EntityManagerFactory`, transaction manager.
2. **Starters** — curated dependency bundles. `spring-boot-starter-web` pulls in MVC + Tomcat + Jackson + Validation in one declaration.
3. **Embedded server** — Tomcat (or Jetty/Undertow) runs INSIDE your fat JAR. No external server install needed. `java -jar app.jar` starts the whole stack.
4. **`application.properties` / `application.yml`** — typed, environment-aware configuration loaded automatically.
5. **Actuator** — production-ready endpoints (`/health`, `/metrics`, `/loggers`) with one starter.

### How to say it in the panel (the one-liner)
> *"Spring is the framework — IoC, MVC, JDBC, security. Spring Boot is an opinionated layer on top: auto-configuration based on classpath, curated starters, embedded server in a fat JAR, externalized properties, and Actuator. Same framework underneath; Boot just removes the configuration tax."*

---

## 2. Inversion of Control (IoC) and Dependency Injection (DI)

### The problem before IoC
In traditional code, classes create their own dependencies:

```java
public class OrderService {
    private InventoryRepository inventoryRepo = new InventoryRepository();
    private PaymentGateway gateway = new StripeGateway();
    // ...
}
```

Problems:
- `OrderService` is **tightly coupled** to `StripeGateway`. Can't swap to PayPal without editing this class.
- Hard to test — you can't substitute a mock `PaymentGateway`.
- The class is responsible for both BUSINESS LOGIC and OBJECT WIRING — two concerns.

### Inversion of Control — flip the responsibility

Instead of `OrderService` creating its dependencies, **the framework creates them and provides them**.

```java
public class OrderService {
    private final InventoryRepository inventoryRepo;
    private final PaymentGateway gateway;

    // Spring will provide these via the constructor
    public OrderService(InventoryRepository inventoryRepo, PaymentGateway gateway) {
        this.inventoryRepo = inventoryRepo;
        this.gateway = gateway;
    }
}
```

This is **constructor injection** — the most idiomatic form. Spring sees the constructor, finds matching beans in its container, and passes them in.

### The three forms of DI

| Form | Example | When to use |
|---|---|---|
| **Constructor injection** (preferred) | `public OrderService(InventoryRepo r) { this.r = r; }` | Required dependencies. Lets the field be `final`. Easy to test. |
| **Setter injection** | `@Autowired public void setRepo(InventoryRepo r) { ... }` | Optional dependencies. Allows reconfiguration. |
| **Field injection** (avoid) | `@Autowired private InventoryRepo repo;` | Quick to write, but hard to test, hides circular deps, can't be `final`. |

**Senior signal:** always default to constructor injection. Lombok's `@RequiredArgsConstructor` generates it automatically — `@Service @RequiredArgsConstructor public class OrderService { private final InventoryRepo repo; }`.

### Why does this matter?
- **Testability** — in tests you just `new OrderService(mockRepo, mockGateway)`. No magic, no Spring needed.
- **Decoupling** — swap `StripeGateway` for `PayPalGateway` without touching `OrderService`. Strategy pattern + DI.
- **Lifecycle** — Spring controls when objects are created, configured, destroyed.

---

## 3. Beans and the Container

### What is a bean?
A **bean** is just a Java object whose lifecycle is managed by the Spring container. The container creates it, injects its dependencies, calls its init methods, and destroys it on shutdown.

### How do classes become beans?
Two main ways:

**Way 1: Auto-detection via stereotype annotations** (most common)
```java
@Service public class OrderService { ... }    // auto-scanned
@Repository public class OrderRepository { ... }
@Controller public class OrderController { ... }
@RestController public class OrderRestApi { ... }
@Component public class OrderEventPublisher { ... }
```

Spring scans the package (and sub-packages) of your `@SpringBootApplication` class for these annotations and registers them as beans.

| Annotation | Purpose | Special behavior |
|---|---|---|
| `@Component` | Generic Spring-managed bean | None |
| `@Service` | Business / service layer | None — semantic only |
| `@Repository` | Data access layer | **JPA exception translation** — wraps `PersistenceException` and friends in Spring's unified `DataAccessException` |
| `@Controller` | Web MVC controller (returns view names) | Registered as MVC handler |
| `@RestController` | REST controller | `@Controller + @ResponseBody` — returns are serialized to JSON |

**Way 2: Manual `@Bean` methods inside `@Configuration`**
```java
@Configuration
public class CacheConfig {
    @Bean
    public HazelcastInstance hazelcastInstance() {
        Config config = new Config();
        config.setInstanceName("evernorth-cache");
        return Hazelcast.newHazelcastInstance(config);
    }
}
```

Use `@Bean` when:
- You don't own the class (third-party library — can't add `@Component`)
- You need conditional or programmatic creation
- You want to expose multiple beans of the same type from one class

### The container (`ApplicationContext`)
The **`ApplicationContext`** is Spring's bean container — a registry that holds:
- All bean definitions (where they came from, dependencies, scope)
- All bean instances (currently created)
- Bean post-processors and listeners

When you ask for a bean, the container:
1. Looks up the definition
2. Creates the instance (or returns the cached one for singletons)
3. Resolves dependencies (recursively)
4. Calls lifecycle callbacks (`@PostConstruct`, etc.)
5. Returns the bean

You almost never interact with `ApplicationContext` directly — Spring does it for you when you have `@Service`/`@Autowired`.

---

## 4. Bean Lifecycle

When Spring creates a bean, it goes through these phases:

```
1. Instantiation         → call the constructor
2. Property population   → inject @Autowired dependencies
3. *Aware callbacks      → BeanNameAware, BeanFactoryAware, ApplicationContextAware
4. BeanPostProcessor     → before-init callbacks (e.g., proxy creation for @Async, @Transactional)
5. Init                  → @PostConstruct method, then InitializingBean.afterPropertiesSet, then init-method
6. BeanPostProcessor     → after-init callbacks
7. Bean is ready         → application uses it
...
8. Destroy (on shutdown) → @PreDestroy, then DisposableBean.destroy, then destroy-method
```

### What's important to know
- `@PostConstruct` runs once after dependencies are injected. Good for connection setup, cache pre-warming.
- `@PreDestroy` runs once before shutdown. Good for cleanup (close connections, flush queues).
- Spring uses `BeanPostProcessor` to wrap beans in proxies — this is how `@Transactional` and `@Async` work under the hood.

---

## 5. Bean Scopes

By default, every Spring bean is a **singleton** — one instance per `ApplicationContext`. There are 6 standard scopes:

| Scope | One instance per | Common use |
|---|---|---|
| **singleton** (default) | ApplicationContext | Stateless services, repositories — most beans |
| **prototype** | Each injection / `getBean()` call | Stateful objects you don't want to share |
| **request** | HTTP request | Per-request data carriers (web only) |
| **session** | HTTP session | Per-user data (web only) |
| **application** | ServletContext | Long-lived web-app data |
| **websocket** | WebSocket session | Per-WebSocket connection |

```java
@Service
@Scope("prototype")
public class StatefulProcessor { ... }
```

**Senior gotcha:** if you inject a `prototype` bean into a `singleton`, you get the SAME prototype instance every time (because the singleton was created once). To get a fresh prototype each call, inject a `Provider<StatefulProcessor>` or `ObjectFactory`.

---

## 6. `@SpringBootApplication` — The Holy Trinity

`@SpringBootApplication` is a meta-annotation combining three:

```java
@SpringBootApplication                     // = @SpringBootConfiguration
                                           //   @EnableAutoConfiguration
                                           //   @ComponentScan
public class CustomerSupportApp {
    public static void main(String[] args) {
        SpringApplication.run(CustomerSupportApp.class, args);
    }
}
```

### `@SpringBootConfiguration`
A specialization of `@Configuration` — marks this class as a source of bean definitions and Spring config. Functionally similar to `@Configuration`, just Boot-flavored.

### `@EnableAutoConfiguration`
Triggers the auto-configuration mechanism (next section). This is **the magic**.

### `@ComponentScan`
Scans the package of this class **AND ALL SUB-PACKAGES** for `@Component`, `@Service`, `@Repository`, `@Controller`, etc.

### Why placement of the main class matters

If you put your `@SpringBootApplication` class in `com.evernorth.csp.boot`, but your services are in `com.evernorth.csp.service`, those packages are **siblings**, not sub-packages. Component scanning won't reach them → `NoSuchBeanDefinitionException` at startup.

**Fix #1 (cleanest):** Put the main class in the **root package** of your project — `com.evernorth.csp.CustomerSupportApp`. All sub-packages get scanned automatically.

**Fix #2:** Override the scan:
```java
@SpringBootApplication(scanBasePackages = "com.evernorth.csp")
```

**Fix #3:** Marker classes:
```java
@ComponentScan(basePackageClasses = { ServiceMarker.class, ControllerMarker.class })
```

This is one of the most-asked "gotcha" questions in Spring panels.

---

## 7. Auto-Configuration — How Spring Boot Knows What to Configure

This is the most-asked Spring Boot internals question. Take your time here.

### The five-step mechanism

**Step 1.** `@SpringBootApplication` includes `@EnableAutoConfiguration`, which imports a special class: `AutoConfigurationImportSelector`.

**Step 2.** That selector reads a magic file from EVERY JAR on the classpath:
```
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```
*(In Spring Boot 2.6 and earlier, this was `META-INF/spring.factories` under the key `EnableAutoConfiguration`.)*

Each line in that file is a fully-qualified class name like:
```
org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration
org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
```

**Step 3.** Each of these is an **auto-configuration class** — a `@Configuration` annotated with conditions. Example:
```java
@AutoConfiguration
@ConditionalOnClass({ DataSource.class, EmbeddedDatabaseType.class })
@EnableConfigurationProperties(DataSourceProperties.class)
public class DataSourceAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public DataSource dataSource(DataSourceProperties properties) { ... }
}
```

**Step 4.** Each candidate is **gated by `@Conditional*` annotations**. The auto-config class only contributes its beans if its conditions match.

| Condition | Triggers when |
|---|---|
| `@ConditionalOnClass(X.class)` | X is on the classpath |
| `@ConditionalOnMissingClass("X")` | X is NOT on the classpath |
| `@ConditionalOnBean(X.class)` | A bean of X is already registered |
| `@ConditionalOnMissingBean(X.class)` | NO bean of X exists yet |
| `@ConditionalOnProperty(name = "foo", havingValue = "true")` | Property is set |
| `@ConditionalOnWebApplication` | App is a web app |
| `@ConditionalOnExpression("...")` | SpEL evaluates to true |

**Step 5.** Surviving auto-configs register their `@Bean` methods. **Each bean is itself `@ConditionalOnMissingBean`** — meaning if YOU define your own `DataSource`, your bean wins. Auto-config never overrides your beans. Just provides defaults when you don't.

### Concrete example flow

You add `spring-boot-starter-web` to your pom.xml. What happens at startup?

1. The starter pulls in `tomcat-embed-core.jar`, `spring-webmvc.jar`, `jackson-databind.jar`.
2. `@EnableAutoConfiguration` reads the imports file, finds `WebMvcAutoConfiguration` and `EmbeddedWebServerFactoryCustomizerAutoConfiguration`.
3. `WebMvcAutoConfiguration` has `@ConditionalOnClass({ DispatcherServlet.class })` → matches (it's on classpath).
4. It registers: `DispatcherServlet`, `HttpMessageConverter`s for JSON (Jackson), default error handler, etc.
5. `EmbeddedWebServerFactoryCustomizerAutoConfiguration` matches (Tomcat is on classpath) → registers a `TomcatServletWebServerFactory`.
6. Boot starts an embedded Tomcat on port 8080.

All without you writing a line of XML or `@Bean` config.

### How to debug what auto-configurations fired
Set in `application.properties`:
```properties
debug=true
```

On startup you get a "POSITIVE matches / NEGATIVE matches" report. Or hit `/actuator/conditions` if Actuator is enabled.

---

## 8. The Configuration Hierarchy (Where do my properties come from?)

Spring Boot loads properties from many places, with a strict order of precedence (later wins):

1. **Default properties** (your `application.yml` or `application.properties`)
2. **`@PropertySource`** annotated config classes
3. **Profile-specific files** (`application-prod.yml`)
4. **OS environment variables** (`SPRING_DATASOURCE_URL` → `spring.datasource.url`)
5. **Java system properties** (`-Dspring.profiles.active=prod`)
6. **Command-line args** (`--server.port=9090`) — highest priority

This is why you can change behavior without rebuilding — set an env var on your OpenShift pod and the value overrides the YAML default.

### Profiles
Conditional config based on environment:
```yaml
# application.yml (default)
server:
  port: 8080

# application-prod.yml (prod-only)
server:
  port: 80
logging:
  level:
    com.evernorth: WARN
```

Activate with `--spring.profiles.active=prod` or env var `SPRING_PROFILES_ACTIVE=prod`.

```java
@Service
@Profile("prod")
public class RealPaymentGateway { ... }   // only registered in prod

@Service
@Profile("!prod")
public class StubPaymentGateway { ... }   // registered everywhere except prod
```

---

## 9. Tying It Back to Your Daily Work at Evernorth

When you start a new microservice on the Customer Support Portal, the flow is:

1. Maven pulls `spring-boot-starter-web`, `spring-boot-starter-data-mongodb`, `spring-boot-starter-oauth2-resource-server`, etc.
2. You write `@SpringBootApplication` in the root package.
3. You write `@RestController`, `@Service`, `@Repository` — Spring auto-detects via component scan.
4. You declare `application.yml` with `mongo.uri`, `okta.issuer`, etc.
5. `mvn package` produces a fat JAR.
6. OpenShift runs `java -jar app.jar`. Boot auto-configures Tomcat, Mongo, OAuth2 resource server, Actuator endpoints.
7. ArgoCD detects the new image tag in Git and syncs to OpenShift.

Almost zero boilerplate. That's why Spring Boot is the default choice for enterprise Java today.

---

## 10. Test Your Understanding (close the doc and try)

Without re-opening this file, can you explain — out loud, to a wall:

1. The difference between Spring and Spring Boot, in 30 seconds?
2. Why constructor injection is preferred over field injection?
3. The three things `@SpringBootApplication` actually does?
4. The five-step auto-configuration mechanism?
5. Why a `@Service` class might not be picked up if the main class is in a sub-package?
6. The difference between `@Component` and `@Bean`?
7. What `@ConditionalOnMissingBean` does and why it matters?

If yes to most → you're ready for the Q&A drill in `02-qa.md` (drill that tomorrow).

If you stumbled on 3+ → re-read those sections now. Don't move to the Q&A until the concepts are clear.

---

## Next

Tomorrow morning (Friday): drill `02-qa.md` for this topic. Then move to topic `02-rest-api-design`.

For now, take a 10-minute break, then move to topic `02-rest-api-design/01-concepts.md`.
