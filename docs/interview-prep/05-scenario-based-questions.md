# Scenario-Based Spring Boot & REST Interview Questions

Senior interviewers don't ask "What is `@Autowired`?" They ask "**What happens if...?**" These questions test whether you actually understand the mechanics, or just memorized annotations.

Each entry is a real scenario, the short answer for the room, and the deep "why" you can dive into if they pull on the thread.

---

## Sections

1. [Spring vs Spring Boot fundamentals](#1-spring-vs-spring-boot-fundamentals)
2. [Project setup: parent POM, starters, dependencies](#2-project-setup-parent-pom-starters-dependencies)
3. [`@SpringBootApplication` placement and component scanning](#3-springbootapplication-placement-and-component-scanning)
4. [Bean creation, DI, and circular dependencies](#4-bean-creation-di-and-circular-dependencies)
5. [Auto-configuration internals](#5-auto-configuration-internals)
6. [`@Transactional` pitfalls and rollback](#6-transactional-pitfalls-and-rollback)
7. [Stereotypes: `@Component` vs `@Service` vs `@Repository`](#7-stereotypes-component-vs-service-vs-repository)
8. [REST: `@RestController` vs `@Controller`, path vs query params](#8-rest-restcontroller-vs-controller-path-vs-query-params)
9. [Global exception handling scenarios](#9-global-exception-handling-scenarios)
10. [Logging without changing `application.properties`](#10-logging-without-changing-applicationproperties)
11. [Properties, profiles, and configuration overrides](#11-properties-profiles-and-configuration-overrides)
12. [JPA / Hibernate scenarios](#12-jpa--hibernate-scenarios)
13. [Embedded server, port, and packaging scenarios](#13-embedded-server-port-and-packaging-scenarios)
14. [Misc gotchas](#14-misc-gotchas)

---

## 1. Spring vs Spring Boot fundamentals

### Q1.1 — Spring vs Spring Boot. What's the difference?

**Short answer:** Spring is the framework (IoC container, MVC, JDBC, etc.). Spring Boot is an opinionated layer **on top of** Spring that gives you auto-configuration, starters, embedded servers, and zero-XML setup.

**Detail:**

| Concern | Plain Spring | Spring Boot |
|---|---|---|
| Configuration | XML or Java config, you wire most of it | Auto-configuration via classpath detection |
| Dependencies | Pick versions yourself, debug conflicts | Curated set via `spring-boot-starter-*` and parent POM |
| Web container | Deploy a WAR to external Tomcat/Jetty | Embedded Tomcat/Undertow/Jetty inside a JAR |
| `DispatcherServlet` | You register it (web.xml or `WebApplicationInitializer`) | Auto-registered |
| Properties | `@PropertySource`, `Environment` | `application.properties`/`yml`, layered overrides |
| Production endpoints | Build your own | Actuator (`/health`, `/metrics`, `/prometheus`) |
| Time-to-first-endpoint | Hours | Minutes |

**One-liner you can drop:** *"Spring Boot is Spring + sane defaults + a fat-jar runner. The framework underneath is identical — Boot just removes the configuration tax."*

### Q1.2 — Can a Spring Boot app run without Spring?

No. Spring Boot **depends on** Spring Framework. Boot is not a fork or replacement; it's a set of `spring-boot-*` artifacts that bring in `spring-core`, `spring-context`, `spring-web`, etc., and add auto-configuration.

### Q1.3 — Can you migrate a plain Spring app to Spring Boot?

Yes, incrementally:
1. Add `spring-boot-starter-parent` (or import the BOM) to your `pom.xml`.
2. Add the starter(s) for the modules you use (`spring-boot-starter-web`, `-data-jpa`, etc.) and remove the manual versions.
3. Create a `@SpringBootApplication` main class.
4. Move `web.xml` config to Java config or delete it (embedded server handles it).
5. Convert `application-context.xml` to `@Configuration` classes (or use `@ImportResource("classpath:spring-context.xml")` if you want to keep XML temporarily).
6. Replace `@PropertySource` with `application.properties`.
7. Run `java -jar app.jar` instead of deploying to external Tomcat.

---

## 2. Project setup: parent POM, starters, dependencies

### Q2.1 — What happens when you add `spring-boot-starter-parent` to a Spring project?

**Three concrete things change:**

1. **Managed dependency versions.** The parent declares `<dependencyManagement>` for ~250 commonly-used libraries (Spring, Hibernate, Jackson, Lombok, etc.). Any dependency you list **without a version** inherits the curated, mutually-compatible version.

2. **Default plugin configuration.** Surefire (test runner), Failsafe (integration tests), the Spring Boot Maven plugin, the `repackage` goal (fat-jar build), Java compiler defaults — all preconfigured.

3. **Sensible build defaults.** Resource filtering (`@property@` placeholders in resources are replaced from POM properties), UTF-8 encoding, Java version source/target.

**One thing it does NOT do:** add any actual code dependencies. The parent has `dependencyManagement`, not `dependencies`. You still have to pick which starters you want.

**If you can't extend the parent** (you already extend a corporate parent), import the BOM:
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

### Q2.2 — What happens if I add `spring-boot-starter-web` to a plain Spring application?

**Concretely:** the starter pulls in:
- `spring-web`, `spring-webmvc` (the HTTP/MVC support — you may have had these already)
- `spring-boot-starter-tomcat` (embedded Tomcat)
- `jackson-databind` (JSON serialization)
- `hibernate-validator` (Bean Validation)
- `spring-boot-autoconfigure` (the auto-config jars)
- `spring-boot` (the runner)

**Without `@SpringBootApplication`** on your main class, none of the auto-configuration fires — you just get the jars. Adding the starter alone is necessary but not sufficient for "Spring Boot behavior."

**With `@SpringBootApplication`**, on next startup Spring Boot detects Tomcat on the classpath, auto-configures `DispatcherServlet`, registers default `HttpMessageConverter`s, picks up your `@RestController`s, and starts an embedded server on port 8080 — all without you writing any of that yourself.

### Q2.3 — I added `spring-boot-starter-data-jpa` but startup fails with "Failed to determine a suitable driver class." Why?

Spring Boot's JPA auto-configuration runs because Hibernate is on the classpath. It tries to build a `DataSource`, but you didn't add a JDBC driver dependency (e.g., `h2`, `postgresql`) **and** didn't set `spring.datasource.url`. Auto-config fails with a clear error.

**Fix:** add a driver dep and either set `spring.datasource.url` or rely on the embedded H2 default.

### Q2.4 — Two different versions of the same dep show up in `mvn dependency:tree`. What happens?

Maven uses **nearest-wins** resolution: the version at the shortest path from your project wins. The Spring Boot parent fixes this in most cases by pinning curated versions in `dependencyManagement`. If you see drift, check that you didn't override a version explicitly in your `<dependencies>`.

---

## 3. `@SpringBootApplication` placement and component scanning

### Q3.1 — What happens if I move my `@SpringBootApplication` class to a sub-package, say from `com.example` to `com.example.boot`?

`@SpringBootApplication` includes `@ComponentScan` with **no `basePackages`**, which defaults to **the package of the annotated class and all sub-packages**. So if your beans live under `com.example.service`, `com.example.controller`, etc., and you move the main class down to `com.example.boot`, those packages are now **siblings**, not sub-packages — Spring will not find them, and you'll get `NoSuchBeanDefinitionException` or unmapped controllers.

**Three fixes:**
1. **Move the main class back up** to the topmost package. (Cleanest.)
2. **Override the scan base packages:**
   ```java
   @SpringBootApplication(scanBasePackages = "com.example")
   public class Application { ... }
   ```
3. **Use a marker class** for cleanliness:
   ```java
   @SpringBootApplication
   @ComponentScan(basePackageClasses = { ServiceMarker.class, ControllerMarker.class })
   ```

**Convention:** put `@SpringBootApplication` in the **root package** of your app. Everything else lives in sub-packages. This is the single most-bitten-by mistake new Spring Boot devs make.

### Q3.2 — What does `@ComponentScan(basePackages = "com.example")` actually do?

It tells Spring to recursively walk that package, find every class annotated with a stereotype (`@Component`, `@Service`, `@Repository`, `@Controller`, `@RestController`, `@Configuration`), and register it as a bean. Sub-packages are included by default.

### Q3.3 — What if I have two `@SpringBootApplication` classes in the same project?

You can only `SpringApplication.run(...)` one of them. The classpath/Maven build can produce only one runnable jar with one main class (set via the `start-class` property, or detected by the Boot Maven plugin). If both have `@ComponentScan` defaulting to their own package, you'll get **two different scan roots** depending on which you launch — confusing but not strictly broken.

### Q3.4 — A `@Component` in a separate library JAR is not being picked up. Why?

Component scanning only walks the packages rooted at your `@ComponentScan` base. If the library's classes are in `com.thirdparty.utils` and your scan root is `com.example`, the library won't be scanned.

**Fix options:**
1. Add `com.thirdparty.utils` to `scanBasePackages`.
2. Have the library ship a `@Configuration` class and import it: `@Import(ThirdPartyConfig.class)`.
3. (Best practice for libraries) the library defines a `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` file referencing its `@AutoConfiguration` class — Spring Boot picks it up automatically.

---

## 4. Bean creation, DI, and circular dependencies

### Q4.1 — Two beans depend on each other (`A → B`, `B → A`). What happens?

**Field/setter injection:** Spring resolves it. It half-creates A, puts it into the singleton cache as a "still-being-initialized" reference, builds B (which sees the half-built A), then finishes A. Works, but fragile — if A's `@PostConstruct` calls into B, and B's setter hasn't been wired yet, you get `NullPointerException`.

**Constructor injection:** Spring fails fast with `BeanCurrentlyInCreationException` because it can't construct A without B and can't construct B without A.

### Q4.2 — How do you fix a circular dependency without just slapping `@Lazy` on it?

Three good fixes, in order of preference:

1. **Refactor.** Most circular deps signal a missing class — extract a third bean `C` that both `A` and `B` depend on. This is the architectural answer.

2. **Use `ApplicationEventPublisher`** to break the cycle if one direction is purely a notification:
   ```java
   class A {
       private final ApplicationEventPublisher events;
       void doX() { events.publishEvent(new XHappened(...)); }   // B listens
   }
   ```

3. **Setter injection on one side**, leaving the other constructor-based. The setter-injected side becomes a half-built bean Spring can finish later.

**Last resort:** `@Lazy`. It works (Spring injects a proxy that resolves the real bean on first call), but it papers over a design problem.

### Q4.3 — What if I have two beans of the same type? How does Spring pick one?

By default it throws `NoUniqueBeanDefinitionException` at startup.

**Three resolutions:**
1. `@Primary` on one of them → picked when no qualifier is given.
2. `@Qualifier("name")` at the injection point → picks by name.
3. Inject `List<MyBean>` or `Map<String, MyBean>` → get all of them.

### Q4.4 — A singleton bean has a field-injected `prototype` bean. Why is it always the same instance?

Singletons are constructed once. Field injection resolves dependencies at construction time, so the prototype reference is locked in.

**Fixes:**
- Inject `ObjectProvider<MyPrototype>` and call `.getObject()` each time you need a fresh instance.
- Use `@Lookup` method injection.
- Inject `Provider<MyPrototype>` (JSR-330).

### Q4.5 — What's the bean creation order?

Spring builds the dependency graph and instantiates in topological order — leaves first, roots last. You generally don't control this; if you must, use `@DependsOn("otherBean")`.

`@Configuration` classes themselves are processed early so `@Bean` methods can be discovered before the beans they declare are needed.

### Q4.6 — Why does `this.someMethod()` from inside the same class skip `@Transactional`?

Spring AOP is implemented as a **proxy** wrapping the target bean. External callers (other beans) call methods *on the proxy*, which lets the proxy intercept and start a transaction. But `this` inside the bean refers to the **target instance**, not the proxy. Self-calls bypass the proxy → no transaction.

**Fixes:**
- Extract the transactional method to a separate bean.
- Self-inject: `@Autowired @Lazy private Self self;` then call `self.someMethod()`.
- Move the call out of the same class entirely.

### Q4.7 — `@Bean` method calls another `@Bean` method in the same `@Configuration` class. Singleton or new instance each call?

**Singleton.** `@Configuration` classes are CGLIB-proxied; method-to-method calls inside go through the proxy, which returns the cached singleton from the container.

If the same class is annotated with `@Component` instead of `@Configuration` (so-called "lite" mode), the proxy is **not** applied, and each method call creates a new instance — usually a bug.

---

## 5. Auto-configuration internals

### Q5.1 — How does `@EnableAutoConfiguration` actually work?

**The mechanism in five steps:**

1. `@SpringBootApplication` includes `@EnableAutoConfiguration`, which imports `AutoConfigurationImportSelector`.
2. `AutoConfigurationImportSelector.selectImports(...)` reads the file `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` from every JAR on the classpath. (Pre-2.7: the legacy location was `META-INF/spring.factories` under the key `EnableAutoConfiguration`.)
3. Each line in that file is the fully-qualified name of a `@AutoConfiguration` class — e.g., `org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration`.
4. Spring loads each candidate, but each is **gated** by `@Conditional*` annotations. A class only contributes beans if its conditions are true.
5. Surviving auto-configurations register their `@Bean` methods, but each bean is itself `@ConditionalOnMissingBean` — so your own `@Bean` definitions always win.

**The conditional annotations to know:**
| Annotation | Triggers when |
|---|---|
| `@ConditionalOnClass(X.class)` | `X` is on the classpath |
| `@ConditionalOnMissingClass` | Class is **not** present |
| `@ConditionalOnBean(X.class)` | A bean of type X is already registered |
| `@ConditionalOnMissingBean(X.class)` | No bean of X exists yet |
| `@ConditionalOnProperty(name = "foo", havingValue = "true")` | Property is set |
| `@ConditionalOnWebApplication` | Servlet or reactive web app |
| `@ConditionalOnExpression("...")` | SpEL evaluates true |

**Order matters.** `@AutoConfiguration` supports `before` / `after`, so e.g. `JpaRepositoriesAutoConfiguration` is ordered after `DataSourceAutoConfiguration` — the data source must exist before JPA can configure repositories on top of it.

**Diagnose what fired** by setting `debug=true` in `application.properties` (or hitting `/actuator/conditions`). You get a "POSITIVE" / "NEGATIVE" report explaining each auto-config decision.

### Q5.2 — How do you write a custom auto-configuration?

```java
@AutoConfiguration
@ConditionalOnClass(MyService.class)
@ConditionalOnProperty(prefix = "myapp", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(MyProps.class)
public class MyAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MyService myService(MyProps props) {
        return new MyService(props.getEndpoint());
    }
}
```

Then declare it in `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`:

```
com.mycorp.MyAutoConfiguration
```

Now any consumer that puts your library on the classpath gets `MyService` for free, and can override it by defining their own `MyService` bean.

### Q5.3 — How do you exclude an auto-configuration?

```java
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
```

Or in properties:
```properties
spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
```

### Q5.4 — `@SpringBootApplication` and `@EnableAutoConfiguration` — when do you use one vs the other?

99% of the time use `@SpringBootApplication` (it bundles `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan`). Use `@EnableAutoConfiguration` directly only in unusual cases — e.g., a test class that imports specific configuration manually.

---

## 6. `@Transactional` pitfalls and rollback

### Q6.1 — Why might `@Transactional` fail to roll back?

Three classic reasons:

1. **Self-invocation.** Calling a `@Transactional` method from another method in the same class bypasses the proxy → no transaction, no rollback.
2. **Checked exception.** By default Spring rolls back only on `RuntimeException` and `Error`. Checked exceptions commit. Override:
   ```java
   @Transactional(rollbackFor = Exception.class)
   ```
3. **Method visibility.** AOP proxies (CGLIB) only intercept `public` methods. `@Transactional` on a `private`, `package-private`, or `protected` method is silently ignored.

Less common but real:
4. **`try`/`catch` swallows the exception.** No exception escapes the method → Spring sees a normal return → commit.
5. **Wrong `PlatformTransactionManager`.** If you have multiple data sources, the annotation must specify which manager to use.
6. **`@Transactional` on a class loaded before AOP infrastructure is ready** (rare, usually in test setups).

### Q6.2 — `@Transactional(propagation = REQUIRES_NEW)` — what happens to the outer transaction?

The outer transaction is **suspended**. A brand-new physical transaction starts for the inner method. Whatever happens inside doesn't affect the outer transaction's commit/rollback decision. When the inner finishes, the outer resumes.

Use it for "audit log even if the main transaction rolls back" — the audit insert lives in `REQUIRES_NEW` so it commits independently.

### Q6.3 — Why does `@Transactional` on a private method silently do nothing?

Spring uses CGLIB or JDK-proxy AOP. The proxy is a subclass (CGLIB) or implements an interface (JDK). It can only intercept methods that are visible to it — i.e., `public`. Private methods are invisible to subclasses, so the proxy can't override them, and the annotation is dropped.

### Q6.4 — `readOnly = true` — what does it actually do?

Two effects:
1. **Hibernate skips dirty-checking** for managed entities (small perf win on read-heavy paths).
2. **Some JDBC drivers** route the connection to a read replica or set `Connection.setReadOnly(true)`, which can hint the database to skip transaction-log work.

It does **not** reject `INSERT`/`UPDATE` SQL — if you somehow execute a write inside a `readOnly` transaction, behavior depends on the DB. Postgres throws; MySQL may silently allow it.

### Q6.5 — Where should I put `@Transactional` — service or repository?

**Service.** Your business operation is the unit of work — multiple repository calls together. Putting it on the service means all those calls run in the same transaction.

Spring Data JPA already wraps each repository method in its own transaction (via `SimpleJpaRepository`), so adding `@Transactional` to a repository method just narrows that scope. For a service method that calls three repository methods, you want one transaction, not three.

---

## 7. Stereotypes: `@Component` vs `@Service` vs `@Repository`

### Q7.1 — `@Component` vs `@Service` vs `@Repository` — what's the actual difference?

**Functionally**, all three register a bean. Spring's `ClassPathScanningCandidateComponentProvider` picks them up identically.

**Semantically**, they communicate intent — service-layer, persistence-layer, generic component.

**Mechanically**, only `@Repository` is special:
- It triggers **Spring's exception translation**. A `PersistenceExceptionTranslationPostProcessor` wraps `@Repository` beans and converts platform-specific persistence exceptions (`HibernateException`, JDBC `SQLException` subclasses) into Spring's `DataAccessException` hierarchy — which is unchecked. This means your service code can `catch (DataAccessException e)` regardless of whether the underlying provider is Hibernate or JPA or MyBatis.

### Q7.2 — Is there a difference between `@Component` and `@Bean`?

Yes, fundamentally:
- `@Component` is **class-level** — Spring discovers the class via component scanning and instantiates it.
- `@Bean` is **method-level** — used inside a `@Configuration` class. The method's return value is registered as a bean. Use it when you don't own the class (third-party, no `@Component` on it) or when construction needs custom logic.

```java
@Configuration
class AppConfig {
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
```

### Q7.3 — Bean vs Component — what is a "bean"?

A **bean** is any object whose lifecycle Spring manages. "Component" is one specific way to *declare* a bean (via the `@Component` annotation and component scanning). Beans can also come from `@Bean` methods, XML, `BeanDefinitionRegistryPostProcessor`, etc. So all `@Component`s are beans, but not all beans are `@Component`s.

### Q7.4 — Could I just use `@Component` everywhere?

Yes, technically — code would compile and run. But you'd:
- Lose the JPA exception translation that `@Repository` enables.
- Hide intent from readers and tools (IDE filters, code-search).
- Confuse future maintainers.

Use the right stereotype for each layer.

---

## 8. REST: `@RestController` vs `@Controller`, path vs query params

### Q8.1 — `@RestController` vs `@Controller` — what's the practical difference?

`@RestController` = `@Controller` + `@ResponseBody` (applied to every method). Return values are serialized to the response body via an `HttpMessageConverter` (JSON by default).

`@Controller` is for traditional MVC where methods return a **view name** (e.g., `"customer-detail"`) that gets resolved by a `ViewResolver` to a Thymeleaf/JSP/Freemarker template. The body of the response is the rendered HTML.

Use `@RestController` for JSON/XML APIs. Use `@Controller` for server-rendered HTML pages. Mix freely — you can have both in the same app.

### Q8.2 — Can I serve JSON from a `@Controller`?

Yes — annotate the method (or each method) with `@ResponseBody`:
```java
@Controller
class CustomerController {
    @GetMapping("/customers/{id}")
    @ResponseBody
    public Customer get(@PathVariable Long id) { ... }
}
```

That's literally what `@RestController` does for you across the whole class.

### Q8.3 — When should I use path parameters vs query parameters?

**Path params identify a specific resource.** Query params filter, sort, paginate, or refine.

| Use path params for | Use query params for |
|---|---|
| The resource's identity (`/customers/{id}`) | Filtering (`?status=active`) |
| Hierarchical relationships (`/customers/{id}/orders/{orderId}`) | Sorting (`?sort=name,asc`) |
| Required uniqueness | Pagination (`?page=2&size=20`) |
|  | Optional refinement (`?from=2026-01-01`) |
|  | Multiple values (`?tag=red&tag=large`) |

**Concrete examples:**

```
✓ GET /api/customers/42                    ← 42 identifies the resource
✓ GET /api/customers?city=Seattle          ← city filters the collection
✓ GET /api/customers/42/orders?status=PAID ← path identifies, query filters
✗ GET /api/customers?id=42                 ← wrong: id is identity, should be path
✗ GET /api/customers/Seattle               ← wrong: city is a filter, should be query
```

**Rules of thumb:**
- If removing the value still gives you a valid endpoint that returns *something*, it's a query param.
- If the value is **required** and the URL is meaningless without it, it's likely a path param.
- Query params should be optional or have sensible defaults.
- Don't put credentials or secrets in either — they end up in logs.

In Spring:
```java
@GetMapping("/customers/{id}")
public CustomerResponse get(@PathVariable Long id,
                            @RequestParam(required = false) Boolean includeOrders) { ... }
```

### Q8.4 — `@PathVariable` vs `@RequestParam` defaults — what happens if the value is missing?

- **`@PathVariable`** — the URL didn't match the route, so Spring returns 404 before your method runs.
- **`@RequestParam`** — by default required. If missing, `MissingServletRequestParameterException` → 400. Make it optional with `required = false` (and a default if needed):
  ```java
  @RequestParam(required = false, defaultValue = "0") int page
  ```

### Q8.5 — Multiple values for the same query param — how?

`?tag=red&tag=large` →
```java
@RequestParam("tag") List<String> tags
```

Or comma-separated `?tags=red,large` →
```java
@RequestParam("tags") String[] tags     // Spring auto-splits commas
```

### Q8.6 — `@RestController` returns a `String`. Why is the response `text/plain`, not `application/json`?

Because Spring uses `StringHttpMessageConverter` for `String` return values, which writes the raw bytes with `text/plain;charset=UTF-8`. If you wanted JSON, return an object, or wrap explicitly:

```java
return ResponseEntity.ok()
    .contentType(MediaType.APPLICATION_JSON)
    .body("\"hello\"");
```

Better: return `Map.of("message", "hello")` or a record — let Jackson do its job.

---

## 9. Global exception handling scenarios

### Q9.1 — How do you handle exceptions globally in Spring Boot?

Use `@RestControllerAdvice` — a class with `@ExceptionHandler` methods that fire across **every** controller:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> Map.of("field", fe.getField(), "message", fe.getDefaultMessage()))
            .toList());
        return pd;
    }

    @ExceptionHandler(Exception.class)            // catch-all
    public ProblemDetail handleAll(Exception ex) {
        log.error("Unhandled error", ex);
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }
}
```

Why this is the right answer:
- One place for all error handling — DRY.
- Returns RFC 7807 `ProblemDetail` (the modern standard).
- Doesn't leak stack traces to clients.
- Each exception type maps to a specific status code.

### Q9.2 — What's the resolution order if I have multiple `@ExceptionHandler` methods that could match?

Spring picks the **most specific** match. If you have handlers for `RuntimeException` and `IllegalArgumentException`, an `IllegalArgumentException` is routed to the latter. If you have a handler in a single controller class **and** a global one in `@ControllerAdvice`, the controller-local one wins.

### Q9.3 — What if I want to scope a `@ControllerAdvice` to a subset of controllers?

```java
@RestControllerAdvice(basePackages = "com.example.api.public")
public class PublicApiExceptionHandler { ... }

@RestControllerAdvice(assignableTypes = { AdminController.class })
public class AdminExceptionHandler { ... }
```

Useful when public and admin APIs return different error shapes.

### Q9.4 — `@ResponseStatus` on the exception class — when do you use it?

Quick option for simple cases:

```java
@ResponseStatus(HttpStatus.NOT_FOUND)
public class CustomerNotFoundException extends RuntimeException { ... }
```

Now any thrown `CustomerNotFoundException` automatically becomes a 404 with no handler needed. The downside: you can't customize the response body, can't log, can't add headers. For anything beyond the trivial case, prefer `@RestControllerAdvice`.

### Q9.5 — Difference between `@ControllerAdvice` and `@RestControllerAdvice`?

`@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody`. With the REST variant, every handler return value is serialized to the body. Without it, the return is treated as a view name (you'd have to add `@ResponseBody` per method).

For JSON APIs, always `@RestControllerAdvice`.

### Q9.6 — What if my exception escapes the controller advice?

Spring Boot's `BasicErrorController` catches it and renders `/error`. The default response is a JSON body with `timestamp`, `status`, `error`, `path`. You can customize this by extending `DefaultErrorAttributes` or providing your own `ErrorController`.

But — *if your `@ExceptionHandler(Exception.class)` covers everything*, the default error handler never runs. That's the goal.

---

## 10. Logging without changing `application.properties`

### Q10.1 — How can I change the log level at startup without editing `application.properties`?

Five ways, in order of "I just want to do it once" → "I want it permanent":

**1. Command-line argument:**
```bash
java -jar app.jar --logging.level.com.example=DEBUG
java -jar app.jar --logging.level.root=WARN --logging.level.com.example.service=DEBUG
```
Spring Boot parses `--key=value` args as properties.

**2. Environment variable:**
```bash
export LOGGING_LEVEL_COM_EXAMPLE=DEBUG
java -jar app.jar
```
Note the relaxed-binding mapping: dots → underscores, kebab → underscore, all caps.

**3. JVM system property:**
```bash
java -Dlogging.level.com.example=DEBUG -jar app.jar
```

**4. `SPRING_APPLICATION_JSON`:**
```bash
SPRING_APPLICATION_JSON='{"logging.level.com.example":"DEBUG"}' java -jar app.jar
```

**5. At runtime (no restart) via Actuator** — if Actuator is on and the `loggers` endpoint is exposed:
```bash
curl -X POST http://localhost:8080/actuator/loggers/com.example \
     -H "Content-Type: application/json" \
     -d '{"configuredLevel":"DEBUG"}'
```
This is the production-grade answer: change a level on a live pod without redeploying.

**Precedence:** command-line args > `SPRING_APPLICATION_JSON` > env vars > system props > `application.properties`. Most-specific source wins.

### Q10.2 — How do I set log level for the root logger but DEBUG for one package?

```bash
java -jar app.jar \
  --logging.level.root=WARN \
  --logging.level.com.example.service=DEBUG \
  --logging.level.org.hibernate.SQL=DEBUG
```

### Q10.3 — How do I change the log file location at startup?

```bash
java -jar app.jar --logging.file.name=/var/log/myapp.log
# or
java -jar app.jar --logging.file.path=/var/log
```

`logging.file.name` sets a specific file. `logging.file.path` sets a directory; the file is named `spring.log`.

### Q10.4 — How does Actuator's `loggers` endpoint differ from setting properties?

Properties are read at startup. The Actuator endpoint **changes a live `LoggerContext`** at runtime. You can flip a package to DEBUG, capture a problem, and flip back to INFO — all without restart, without losing in-flight requests.

You expose it with:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health, loggers
```

Production tip: lock this down behind authentication.

---

## 11. Properties, profiles, and configuration overrides

### Q11.1 — Property resolution order from least to most specific?

1. `SpringApplication.setDefaultProperties` (in code)
2. `@PropertySource` on `@Configuration` classes
3. `application.properties` / `application.yml` packaged with the app
4. Profile-specific files (`application-prod.yml`)
5. OS environment variables
6. JVM system properties (`-Dkey=value`)
7. Command-line arguments (`--key=value`)
8. `SPRING_APPLICATION_JSON`

Higher numbers override lower ones. This is why you can deploy the same JAR to three environments and only change env vars or args.

### Q11.2 — How do I use different properties for different environments?

Profiles. Create `application-dev.yml`, `application-prod.yml`. Activate one:

```bash
java -jar app.jar --spring.profiles.active=prod
SPRING_PROFILES_ACTIVE=prod java -jar app.jar
```

Or in code: `SpringApplication.run(...).getEnvironment().setActiveProfiles("prod")`.

### Q11.3 — Can I activate multiple profiles?

Yes: `--spring.profiles.active=prod,metrics,canary`. Files are loaded in order; later profiles override earlier ones.

### Q11.4 — What does `@Profile("!dev")` mean?

"Active when the **dev** profile is not active." Useful for prod-only beans that should sit out during local dev.

### Q11.5 — `@Value("${app.foo}")` is empty. Why?

Three common reasons:
1. The property isn't set (typo? wrong file? wrong profile?).
2. The class with `@Value` is not a Spring-managed bean (`new MyClass()` won't get injection).
3. You're reading `@Value` in a constructor before injection has happened (rare).

Always provide a default to avoid silent failure: `@Value("${app.foo:defaultValue}")`.

### Q11.6 — How do I bind a tree of properties to a typed object?

```java
@ConfigurationProperties(prefix = "rewards")
public record RewardsProps(
    BigDecimal firstTier,
    BigDecimal secondTier,
    Duration cacheTtl) {}

@SpringBootApplication
@EnableConfigurationProperties(RewardsProps.class)
public class App {}
```

```yaml
rewards:
  first-tier: 50.00
  second-tier: 100.00
  cache-ttl: 5m              # parses to java.time.Duration
```

Cleaner than scattered `@Value`s, validated with `@Validated`, and refactor-friendly.

---

## 12. JPA / Hibernate scenarios

### Q12.1 — Does H2 create tables automatically from JPA entities?

H2 doesn't — Hibernate does. `spring.jpa.hibernate.ddl-auto=create-drop` (the default for embedded databases) tells Hibernate to scan `@Entity` classes and emit `CREATE TABLE` SQL at startup.

If you delete that property, Spring Boot still applies a smart default: **`create-drop` for embedded DBs, `none` for everything else** (Postgres/MySQL/etc.). So removing the line works fine for H2 but is a no-op for production DBs — that's intentional.

### Q12.2 — `LazyInitializationException` — when and why?

You touched a `LAZY` association after the persistence context (the JPA session) closed. Typical case: returning an entity from a service that's `@Transactional`, then accessing `entity.getChildren()` from a controller — the session ended on service return.

**Fixes:**
- Fetch what you need inside the transaction with `JOIN FETCH` or `@EntityGraph`.
- Map to DTOs **before** returning from the service.
- (Anti-pattern) Open Session In View — keeps the session open through the controller. Default-on in Spring Boot, but considered a smell because it leaks DB calls into the controller layer.

### Q12.3 — N+1 problem — what is it and how do you fix it?

You query N parents and accidentally trigger one child query per parent → N+1 SQL statements.

**Symptoms:** an endpoint that "feels slow," a log full of identical-looking `SELECT * FROM children WHERE parent_id = ?` lines.

**Fixes:**
1. `JOIN FETCH` in JPQL: `SELECT p FROM Parent p JOIN FETCH p.children`.
2. `@EntityGraph(attributePaths = "children")` on the repository method.
3. Hibernate batch fetching: `hibernate.default_batch_fetch_size=20`.

### Q12.4 — `save()` returns a different object than what I passed in. Why?

For new entities, Spring Data JPA calls `entityManager.persist(...)`, which works on the original. For detached entities (already has an ID), it calls `merge(...)`, which **creates a new managed copy** and returns that. The instance you passed in remains detached.

Always use the return value: `customer = repo.save(customer);`.

### Q12.5 — `@ManyToOne` default fetch — eager or lazy?

**Eager.** This is a common surprise — `@OneToMany` and `@ManyToMany` default to lazy, but `@ManyToOne` and `@OneToOne` default to eager. Override:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "customer_id")
private Customer customer;
```

In a real codebase, every `@ManyToOne` should be `LAZY` unless you have a reason otherwise.

### Q12.6 — I deleted a parent but Hibernate didn't delete the children. Why?

You didn't configure cascade. Either:
- Add `cascade = CascadeType.ALL` (or `REMOVE`) on the parent's collection mapping.
- Add `orphanRemoval = true` for "children removed from the collection are deleted."
- Use a database-level `ON DELETE CASCADE` foreign key.

Cascading from the JPA side keeps Hibernate's persistence context in sync. Database-side cascades work but bypass Hibernate's awareness — entities in the persistence context become stale.

---

## 13. Embedded server, port, and packaging scenarios

### Q13.1 — Port 8080 is in use. How do I change the port?

Three ways:

```bash
# Command line
java -jar app.jar --server.port=9090

# Env var
SERVER_PORT=9090 java -jar app.jar

# In application.properties
server.port=9090

# Or to pick any free port:
server.port=0
```

`port=0` is useful in tests — the chosen port is exposed via `LocalServerPort` injection.

### Q13.2 — How do I swap embedded Tomcat for Undertow or Jetty?

Exclude Tomcat from `spring-boot-starter-web` and add the alternative:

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

### Q13.3 — Can I deploy a Spring Boot app to an external Tomcat?

Yes:
1. Change packaging to `<packaging>war</packaging>`.
2. Make your main class extend `SpringBootServletInitializer`:
   ```java
   public class Application extends SpringBootServletInitializer {
       @Override
       protected SpringApplicationBuilder configure(SpringApplicationBuilder b) {
           return b.sources(Application.class);
       }
       public static void main(String[] args) { SpringApplication.run(Application.class, args); }
   }
   ```
3. Mark `spring-boot-starter-tomcat` as `<scope>provided</scope>` so it doesn't ship inside the WAR.

That said — the modern best practice is to deploy fat JARs in containers. External Tomcat deployments are mostly legacy.

### Q13.4 — What's a Spring Boot fat JAR?

A regular JAR doesn't include other JARs as dependencies — they're separate classpath entries. A Spring Boot "fat JAR" (or "uber JAR") packages all dependency JARs **inside** the main JAR under `BOOT-INF/lib/`, plus a custom classloader (`org.springframework.boot.loader.JarLauncher`) that knows how to load classes from nested JARs at runtime.

Built by the `spring-boot-maven-plugin`'s `repackage` goal (default). Run with `java -jar app.jar` — the JVM treats the launcher as the main class, and it sets up the nested classpath before delegating to your `@SpringBootApplication` class.

### Q13.5 — How do I get a graceful shutdown?

```yaml
server:
  shutdown: graceful
spring:
  lifecycle:
    timeout-per-shutdown-phase: 30s
```

On `SIGTERM`, Tomcat stops accepting new connections, waits for in-flight requests to finish (up to the timeout), then exits. Pair this with the orchestrator's `preStop` hook to drain traffic before the kill signal.

---

## 14. Misc gotchas

### Q14.1 — Why did Spring Boot start in **non-web** mode when I expected web mode?

`SpringApplication` infers the application type from the classpath:
- `spring-webmvc` (servlet) → web servlet app
- `spring-webflux` (reactive) and no `spring-webmvc` → reactive app
- Neither → "none" (no embedded server)

If your app starts and immediately exits without listening on a port, you probably have neither web starter on the classpath, or you have `webApplicationType=none` set in properties.

### Q14.2 — `BeanCreationException` at startup mentioning a circular reference. What now?

Read the chain Spring prints. Find the cycle (`A → B → A`). Refactor — extract a third class, use events, or fall back to setter injection on one side. `@Lazy` works but masks design issues.

### Q14.3 — `@Async` annotation does nothing. Why?

Two reasons:
1. You forgot `@EnableAsync` on a `@Configuration` class.
2. Self-invocation — same proxy issue as `@Transactional`.

### Q14.4 — `@Scheduled` task doesn't run. Why?

Forgot `@EnableScheduling` on a `@Configuration` class.

### Q14.5 — `@Cacheable` doesn't cache. Why?

1. Forgot `@EnableCaching`.
2. Self-invocation.
3. The cache name doesn't match an actual cache (with no `CacheManager` providing it). Spring Boot adds a `ConcurrentMapCacheManager` by default.

### Q14.6 — Why is my `@SpringBootTest` so slow?

Each `@SpringBootTest` boots the entire `ApplicationContext`. If you have lots of beans, that's seconds per test class. Two fixes:
1. Use **slice tests** (`@WebMvcTest`, `@DataJpaTest`) where possible.
2. Keep test contexts cacheable across classes — Spring Test caches contexts by configuration. Don't randomize properties; share base configuration.

### Q14.7 — `application.yml` is ignored. Why?

Two common causes:
1. SnakeYAML is missing. Spring Boot pulls it transitively via the starter; but if you excluded it, YAML support disappears.
2. The file is in the wrong directory — should be `src/main/resources/application.yml`. Inside a JAR it ends up at the classpath root.

### Q14.8 — How does Spring Boot decide between `application.properties` and `application.yml` if both exist?

Both are loaded. Properties files win on conflicts because of their order in the property sources. Pick one format and stick with it; mixing is a maintenance hazard.

### Q14.9 — I added `@EnableJpaAuditing` but `@CreatedDate` isn't filling in. Why?

You also need `@EntityListeners(AuditingEntityListener.class)` on the entity (or on a `@MappedSuperclass`). The `@EnableJpaAuditing` flag turns the system on; the listener annotation tells JPA which entities to audit.

For `@CreatedBy`/`@LastModifiedBy`, you also need an `AuditorAware<String>` bean that returns the current user.

### Q14.10 — My Spring Boot app shows different behavior when run from IDE vs `java -jar`. Why?

A few possibilities:
- Different active profiles. The IDE may set `spring.profiles.active=dev` automatically.
- IDE adds resources to the classpath that aren't in the JAR (e.g., test-only configuration).
- IDE runs with `mvn spring-boot:run`, which sets `spring.devtools.restart.enabled=true` and adds additional logging.
- Working directory differs (relative paths break).

When in doubt, run `java -jar` locally and see what's different from the IDE — that's what production will do.

---

## How to use this list

1. Pick a section that maps to a topic the interviewer is probing.
2. State the **short answer** in 1–2 sentences first. Stop talking. See if they want more.
3. If they say "go deeper," walk the **detail** section.
4. End with a **gotcha or trade-off** — that's what makes an answer feel senior rather than recited.

Good luck.
