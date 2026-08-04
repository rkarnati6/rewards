# Spring Boot Fundamentals — Hands-on Exercises

Continuation of the `spring-core` exercises. These four cover the **Spring Boot specific** fundamentals from `docs/prep/01-spring-boot-fundamentals/01-concepts.md`.

## Prerequisites

You should already have done the 5 spring-core exercises (`docs/prep/exercises/spring-core/`). These build on that foundation — same approach, same TDD loop.

## Layout

```
src/main/java/com/learn/spring/boot/
├── lifecycle/    ← Exercise 6 — @PostConstruct, @PreDestroy
├── properties/   ← Exercise 7 — @Value, @ConfigurationProperties
├── profiles/     ← Exercise 8 — @Profile
└── conditional/  ← Exercise 9 — @ConditionalOnProperty (auto-config primitive)
```

Tests mirror the structure under `src/test/java/com/learn/spring/boot/...`.

For each exercise:
1. Read the comment block at the top of the source file.
2. Read the comment block at the top of the test file.
3. Type the test first (red), then the source (green).
4. Try the **break-it experiment** described at the bottom of each comment block.

---

## Exercise 6 — `lifecycle/` — `@PostConstruct` and `@PreDestroy`

**Concept:** When does Spring give your bean a chance to do setup and cleanup?

**Files:**
- `ConnectionPool.java` — fake "connection pool" with init/cleanup hooks.
- `LifecycleApp.java` — bootstrap; opens and closes the context so we see both phases.

**Expected output:**
```
[ConnectionPool] @PostConstruct — opening 5 connections
running...
[ConnectionPool] @PreDestroy  — closing 5 connections
```

**Why this matters:**
- `@PostConstruct` runs once after dependencies are injected — perfect for setup that can't go in the constructor (e.g., requires injected fields).
- `@PreDestroy` runs at context shutdown — close DB pools, flush queues, deregister listeners.
- Spring uses `BeanPostProcessor` infrastructure to invoke these. You'll see the same proxy machinery later for `@Transactional` and `@Async`.

**Break it:**
- Comment out `@PostConstruct` → connections never open. Output skips the first line.
- Move setup logic into the constructor → works, but feels off because the bean is "starting up" before Spring has finished configuring it.

---

## Exercise 7 — `properties/` — `@Value` and `@ConfigurationProperties`

**Concept:** How do you inject configuration into beans? Two styles — single value vs typed group.

**Files:**
- `email.properties` (in `src/main/resources/learn/`) — three keys.
- `EmailSettings.java` — typed record bound via `@ConfigurationProperties`.
- `EmailNotifier.java` — single-value injection via `@Value`.
- `PropertiesApp.java` — bootstrap with `@PropertySource` + `@EnableConfigurationProperties`.

**Expected output:**
```
[Email/@Value] from = noreply@example.com
[Email/@ConfigurationProperties] host=smtp.example.com  port=587  from=noreply@example.com
```

**Why this matters:**
- `@Value("${...}")` is fine for one or two values — but as keys multiply, scattered `@Value`s become hard to refactor and untyped.
- `@ConfigurationProperties(prefix = "email")` binds an entire tree to a strongly-typed object, validates types at startup, and refactors with the IDE.
- Spring Boot uses `@ConfigurationProperties` heavily — `DataSourceProperties`, `KafkaProperties`, etc. are all this same pattern.

**Break it:**
- Change a property type to incompatible (e.g., set `email.port=abc` in the file) → startup fails with a clear binding error.
- Remove `@EnableConfigurationProperties(EmailSettings.class)` → `EmailSettings` is no longer a bean → injection fails.

---

## Exercise 8 — `profiles/` — `@Profile`

**Concept:** Different beans for different environments (dev, test, prod).

**Files:**
- `Greeting.java` — interface.
- `DevGreeting.java` — implementation marked `@Profile("dev")`.
- `ProdGreeting.java` — implementation marked `@Profile("prod")`.
- `ProfilesApp.java` — bootstrap that activates one profile and prints which bean was selected.

**Expected output (with `dev` profile active):**
```
Hello from DEV environment!
```

**With `prod`:**
```
Hello from PROD environment!
```

**Why this matters:**
- Real apps need different config per environment: a stub payment gateway in dev, the real one in prod; a noisy logger in dev, a quiet one in prod.
- Spring's `@Profile` lets you mark beans for selective activation. Activate via `--spring.profiles.active=prod`, env var `SPRING_PROFILES_ACTIVE`, or programmatically.
- `@Profile("!prod")` (negation) means "active in everything except prod" — common for test helpers.

**Break it:**
- Activate neither profile → no `Greeting` bean → `NoSuchBeanDefinitionException`.
- Activate both — startup fails with `NoUniqueBeanDefinitionException`.

---

## Exercise 9 — `conditional/` — `@ConditionalOnProperty`

**Concept:** Conditional bean registration — the same primitive Spring Boot's auto-configuration uses internally.

**Files:**
- `FeatureToggle.java` — simple POJO that prints whether a feature is on.
- `LegacyHandler.java` — registered when `feature.new=false` (or absent).
- `NewHandler.java` — registered only when `feature.new=true`.
- `ConditionalApp.java` — bootstrap that flips the property to demonstrate both paths.

**Expected output (with `feature.new=true`):**
```
[NewHandler] handling request the new way
```

**With `feature.new=false`:**
```
[LegacyHandler] handling request the legacy way
```

**Why this matters:**
- `@ConditionalOnProperty(name = "feature.new", havingValue = "true")` is **the exact mechanism** Spring Boot's auto-configuration uses to decide whether to register beans like `DataSource`, `KafkaTemplate`, etc.
- Combined with `@ConditionalOnClass`, `@ConditionalOnBean`, `@ConditionalOnMissingBean`, this is how `spring-boot-autoconfigure.jar` decides what to wire based on your classpath and your beans.
- Once you can write conditional beans yourself, auto-configuration stops being magic.

**Break it:**
- Set `feature.new=true` in two ways — file vs env var — and confirm env var wins (precedence test).
- Add a `LegacyHandler` bean without `@ConditionalOnProperty` — both handlers exist → `NoUniqueBeanDefinitionException`.

---

## Running an exercise

Each `*App.java` has its own `main`. From IntelliJ: right-click → **Run**.

From the command line:
```bash
mvn -q exec:java -Dexec.mainClass="com.learn.spring.boot.lifecycle.LifecycleApp"
```

Replace package and class for whichever exercise.

## Running the tests

```bash
mvn -Dtest='com.learn.spring.boot.*' test
```

See `TESTS.md` for the test playbook.
