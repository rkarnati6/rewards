# 12-Question Cram Sheet

A focused, 10-minute review sheet covering exactly the questions on the list. Concise answers — what you'd actually say in the interview.

---

## 1. Spring vs Spring Boot

**Spring** is the framework — IoC container, MVC, JDBC, security. **Spring Boot** is an opinionated layer on top that adds:
- **Auto-configuration** based on classpath
- **Starters** (curated dependency bundles)
- **Embedded server** (Tomcat/Jetty/Undertow inside a fat JAR)
- **`application.properties`** as the default config
- **Actuator** for health/metrics endpoints

One-liner: *"Spring Boot is Spring + sane defaults + a fat-jar runner. Same framework underneath; Boot just removes the configuration tax."*

---

## 2. What happens if I add a Spring Boot starter to a Spring application?

Adding `spring-boot-starter-web` (for example) pulls in:
- Spring MVC
- Embedded Tomcat
- Jackson (JSON)
- Hibernate Validator
- `spring-boot-autoconfigure`

**But the jars alone don't activate Boot behavior.** You also need:
- `@SpringBootApplication` on the main class
- `SpringApplication.run(...)` instead of the manual ApplicationContext bootstrap

With both pieces in place, on the next startup Boot detects Tomcat on the classpath, auto-configures `DispatcherServlet`, registers `HttpMessageConverter`s, scans for `@RestController`s, and starts the embedded server on 8080.

---

## 3. Path vs query parameters — when do you use each?

**Path parameters** identify a specific resource. **Query parameters** filter, sort, paginate, or refine.

| Use path for | Use query for |
|---|---|
| Resource identity (`/customers/{id}`) | Filtering (`?status=active`) |
| Hierarchy (`/customers/{id}/orders/{orderId}`) | Sorting (`?sort=name,asc`) |
| Required uniqueness | Pagination (`?page=2&size=20`) |
|  | Optional refinement |

```
✓ GET /api/customers/42                    ← 42 is identity → path
✓ GET /api/customers?city=Seattle          ← city filters → query
✗ GET /api/customers?id=42                 ← wrong: id is identity
✗ GET /api/customers/Seattle               ← wrong: city is a filter
```

**Rule of thumb:** If removing the value still gives a valid URL, it's a query param.

---

## 4. Bean vs Service vs Component

A **bean** is any object whose lifecycle Spring manages. `@Component`, `@Service`, `@Repository`, `@Controller`, `@RestController` are all ways to *declare* a bean — each registers the class with Spring's container.

| Annotation | Purpose | Special behavior |
|---|---|---|
| `@Component` | Generic Spring-managed bean | None |
| `@Service` | Business / service layer | None — semantic only |
| `@Repository` | Data-access layer | **JPA exception translation** (wraps persistence exceptions in `DataAccessException`) |
| `@Controller` / `@RestController` | Web layer | `@RestController` adds implicit `@ResponseBody` |

**One-line answer:** *"All four register a bean. The difference is intent — except `@Repository`, which also enables exception translation."*

---

## 5. `@RestController` vs `@Controller`

`@RestController` = `@Controller` + `@ResponseBody` (applied to every method). Return values are serialized to the response body via an `HttpMessageConverter` (JSON by default).

`@Controller` is for traditional MVC — methods return a **view name** (e.g., `"customer-detail"`) that gets rendered by Thymeleaf/JSP/Freemarker.

**Use `@RestController`** for JSON/XML APIs. **Use `@Controller`** for server-rendered HTML pages.

---

## 6. What happens if I move the `@SpringBootApplication` class to a sub-package?

`@SpringBootApplication` includes `@ComponentScan` with **no `basePackages`** — defaults to **the package of the annotated class and all sub-packages**.

If your beans live under `com.example.service` and you move the main class to `com.example.boot`, those packages are now **siblings**, not sub-packages. Spring won't find them → `NoSuchBeanDefinitionException` or unmapped controllers.

**Three fixes:**
1. **Move the main class back** to the topmost package (cleanest).
2. **Override the scan:**
   ```java
   @SpringBootApplication(scanBasePackages = "com.example")
   ```
3. **Use marker classes:**
   ```java
   @ComponentScan(basePackageClasses = { ServiceMarker.class, ControllerMarker.class })
   ```

**Convention:** put `@SpringBootApplication` in the **root package** of your app.

---

## 7. Change the log level without editing `application.properties`

Five ways, in order of "I just want to do it once" → "I want it permanent":

```bash
# 1. Command line
java -jar app.jar --logging.level.com.example=DEBUG

# 2. Environment variable
LOGGING_LEVEL_COM_EXAMPLE=DEBUG java -jar app.jar

# 3. JVM system property
java -Dlogging.level.com.example=DEBUG -jar app.jar

# 4. SPRING_APPLICATION_JSON
SPRING_APPLICATION_JSON='{"logging.level.com.example":"DEBUG"}' java -jar app.jar

# 5. At runtime via Actuator (no restart)
curl -X POST http://localhost:8080/actuator/loggers/com.example \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel":"DEBUG"}'
```

**Precedence:** command-line args > env vars > system props > `application.properties`. Most-specific source wins.

---

## 8. Global exception handling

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
            .map(fe -> Map.of("field", fe.getField(), "msg", fe.getDefaultMessage()))
            .toList());
        return pd;
    }

    @ExceptionHandler(Exception.class)              // catch-all
    public ProblemDetail handleAll(Exception ex) {
        log.error("Unhandled error", ex);
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }
}
```

**Why this is the right answer:**
- One place for all error handling — DRY.
- Returns RFC 7807 `ProblemDetail` (modern standard).
- Doesn't leak stack traces to clients.
- Each exception type maps to a specific status code.

`@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody`. Use the REST variant for JSON APIs.

**Resolution order:** controller-local `@ExceptionHandler` wins over global; more specific exception type wins over `Exception.class`.

---

## 9. Auto-Configuration internals — how does `@EnableAutoConfiguration` work?

**Five-step mechanism:**

1. `@SpringBootApplication` includes `@EnableAutoConfiguration`, which imports `AutoConfigurationImportSelector`.

2. The selector reads `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` from every JAR on the classpath. *(Pre-2.7 the file was `META-INF/spring.factories` under the key `EnableAutoConfiguration`.)*

3. Each line in that file is a fully-qualified `@AutoConfiguration` class — e.g., `WebMvcAutoConfiguration`.

4. Each candidate is **gated by `@Conditional*`** annotations. It only contributes beans if its conditions match.

5. Surviving auto-configs register their `@Bean` methods, but each bean is itself `@ConditionalOnMissingBean` — so **your own `@Bean` definitions always win**.

**Conditional annotations:**

| Annotation | Triggers when |
|---|---|
| `@ConditionalOnClass(X.class)` | Class is on the classpath |
| `@ConditionalOnMissingBean(X.class)` | No bean of X exists yet |
| `@ConditionalOnBean(X.class)` | A bean of X is already registered |
| `@ConditionalOnProperty(name = "foo", havingValue = "true")` | Property is set |
| `@ConditionalOnWebApplication` | App is a web app |
| `@ConditionalOnExpression("...")` | SpEL evaluates true |

**Order matters.** `@AutoConfiguration` supports `before` / `after` — e.g., `JpaRepositoriesAutoConfiguration` runs after `DataSourceAutoConfiguration` because JPA needs a `DataSource` first.

**Diagnose** what fired: set `debug=true` in `application.properties` (or hit `/actuator/conditions`) → you get a "POSITIVE / NEGATIVE" report.

---

## 10. Circular Dependencies — how does Spring solve it, and how do you fix without `@Lazy`?

**What happens:**
- **Field/setter injection** — Spring resolves it. Half-creates A, puts it in the singleton cache, builds B (which sees the half-built A), finishes A. Works but fragile.
- **Constructor injection** — Spring **fails fast** with `BeanCurrentlyInCreationException`.

**Three fixes (in order of preference):**

1. **Refactor.** Most circular deps signal a missing class — extract a third bean `C` that both `A` and `B` depend on. This is the architectural answer.

2. **Use `ApplicationEventPublisher`** to break the cycle if one direction is purely a notification:
   ```java
   class A {
       private final ApplicationEventPublisher events;
       void doX() { events.publishEvent(new XHappened(...)); }   // B listens
   }
   ```

3. **Setter injection on one side** (leaving constructor-based on the other) — the setter side becomes a half-built bean Spring can finish later.

**Last resort:** `@Lazy`. Works (Spring injects a proxy that resolves the real bean on first call), but it papers over a design problem.

---

## 11. Why might `@Transactional` fail to roll back?

**Three classic reasons:**

1. **Self-invocation.** Calling a `@Transactional` method from another method in the same class bypasses the proxy → no transaction, no rollback.

2. **Checked exception.** By default Spring rolls back only on `RuntimeException` and `Error`. Checked exceptions **commit**. Override:
   ```java
   @Transactional(rollbackFor = Exception.class)
   ```

3. **Method visibility.** AOP proxies (CGLIB) only intercept `public` methods. `@Transactional` on a `private`/package-private/`protected` method is silently ignored.

**Less common but real:**
4. **`try`/`catch` swallows the exception** — no exception escapes → Spring sees a normal return → commit.
5. **Wrong `PlatformTransactionManager`** when you have multiple data sources.

---

## 12. Bonus quick-fire — things they might tag onto these questions

**Q: Default `@Transactional` propagation?** REQUIRED — join existing tx or start new.

**Q: Default isolation in Postgres?** READ COMMITTED.

**Q: Why does `this.someMethod()` skip `@Transactional`?** Because AOP is proxy-based; `this` is the target instance, not the proxy.

**Q: Difference between `@Component` and `@Bean`?** `@Component` is class-level (auto-scanned). `@Bean` is method-level inside `@Configuration` (used when you don't own the class).

**Q: What does `@SpringBootApplication` actually do?** = `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan`.

**Q: How is `@Repository` special?** It enables JPA exception translation (wraps persistence exceptions in `DataAccessException`).

**Q: What's wrong with `Access-Control-Allow-Origin: *` and `allowCredentials: true`?** Browsers reject it; the combination is invalid.

**Q: What's an N+1 query?** Loading N parent rows triggers N more queries to fetch each parent's children/parent. Fix: `JOIN FETCH` or `@EntityGraph`.

**Q: Stateless JWT auth — is CSRF needed?** No — CSRF is for cookie-based browser auth. JWTs in `Authorization: Bearer ...` aren't auto-attached, so CSRF is moot.

---

## 30-second open if they ask "what do you know?"

> "Spring Boot wraps the Spring framework with auto-configuration, starters, and an embedded server. I use `@RestController` for REST endpoints, `@RestControllerAdvice` with `ProblemDetail` for global exception handling, `@Transactional` for transactional boundaries, and `@EntityGraph` or `JOIN FETCH` to avoid N+1. For auth I've used Spring Security's resource server with OAuth2/JWT — most recently as part of the Okta migration we did across our microservices."

---

## How to use this sheet

1. Read top to bottom **once**. Mark anything you can't restate in your own words.
2. For marked items, jump to the corresponding section in `05-scenario-based-questions.md` for the deeper version.
3. Re-read this sheet **right before the interview** as your final 10-minute drill.
