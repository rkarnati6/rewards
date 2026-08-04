# Spring Core — Test Skeletons (Companion to README.md)

Same five exercises, now with **test skeletons** so you learn JUnit 5, Mockito, and Spring Test alongside the actual code.

## How this is organized

```
src/test/java/com/learn/spring/
├── ioc/
│   ├── GreeterUnitTest.java         ← pure JUnit, no Spring, no Mockito
│   └── GreeterSpringTest.java       ← Spring context test
├── di/
│   ├── NotificationServiceMockitoTest.java   ← @Mock + @InjectMocks
│   └── NotificationServiceSpringTest.java    ← full Spring wiring test
├── beans/
│   ├── CheckoutServiceMockitoTest.java       ← multiple mocks
│   └── CheckoutServiceSpringTest.java        ← @Primary / @Qualifier in tests
├── config/
│   ├── CallerMockitoTest.java                ← mock the HttpClient bean
│   └── AppConfigSpringTest.java              ← verify @Bean registers correctly
└── scopes/
    └── ScopesSpringTest.java                 ← assertSame / isNotSameAs
```

## Two flavors of test, side by side

| Test style | When to use | What it proves |
|---|---|---|
| **Pure unit (JUnit + AssertJ)** | The class has no Spring dependencies | The LOGIC is correct |
| **Mockito-driven** | The class collaborates with other beans | The LOGIC is correct given mocked collaborators — and the right calls happen |
| **Spring context (`@SpringJUnitConfig`)** | You need to verify wiring: `@Component`, `@Primary`, `@Qualifier`, `@Bean`, scopes | The WIRING is correct end-to-end |

Each exercise has both styles where useful. **Both are valid; both teach something different.**

## How to use the test files

For each test file:

1. Open the file. Read the comment block at the top.
2. Type the test method(s) and any setup annotations.
3. Run the test (right-click → **Run** in IntelliJ, or `mvn -Dtest=GreeterUnitTest test` from CLI).
4. **First run**: it might fail because the EXERCISE class isn't implemented yet. That's expected — fix the exercise, re-run.
5. Once green, try the **break-it experiments** below.

## TDD loop (recommended)

The natural order:
1. Read the **EXERCISE comment** in the source file.
2. Read the **TEST comment** in the test file.
3. Type the test FIRST (it fails — that's red).
4. Type the exercise implementation (test passes — that's green).
5. Try a "break it" — see the test catch the regression.

## Exercise-by-exercise notes

### Exercise 1 — `ioc/`
- **Unit test**: `new Greeter()` directly, assert `hello()` output. Runs in ~5 ms.
- **Spring test**: Loads the `HelloIocApp` config, autowires the bean, asserts injection succeeded. If `@Component` is missing on `Greeter`, the test fails at injection time with `NoSuchBeanDefinitionException` — you never reach the assertion.

**Break-it:** comment out `@Component` on `Greeter`. Run both tests:
- Unit test still passes (it doesn't need Spring).
- Spring test fails at startup. **Read the error** — it's a classic.

### Exercise 2 — `di/`
- **Mockito test**: `@Mock Notifier`, `@InjectMocks NotificationService`, then `verify(notifier).send("hello world")`. No Spring at all.
- **Spring test**: full context, both real beans, exercise the chain end-to-end.

**Break-it:** in `NotificationService`, change `notifier.send(msg)` to `notifier.send("oops")`. The Mockito test fails because the captured argument doesn't match. That's the value of `verify()` over a plain "did it run?" check.

### Exercise 3 — `beans/`
- **Mockito test**: pass two mocks into the constructor. Verify each was called with its expected amount.
- **Spring test**: load the real context, verify the @Primary bean is `PaypalPaymentProcessor` and the qualifier-injected one is `StripePaymentProcessor`.

**Break-it:** remove `@Primary` from `PaypalPaymentProcessor`. The Spring test fails at startup with `NoUniqueBeanDefinitionException`. Mockito test still passes — it doesn't care about Spring wiring.

### Exercise 4 — `config/`
- **Mockito test**: mock `HttpClient`, verify `Caller.makeRequest()` invokes `client.get("/data")`.
- **Spring test**: load `AppConfig`, fetch the `HttpClient` bean from the context, verify it's wired with the right base URL.

**Break-it:** remove `@Bean` from the `httpClient()` method in `AppConfig`. Spring test fails (no `HttpClient` bean). Mockito test still passes (it builds its own).

### Exercise 5 — `scopes/`
- **Spring test only**: scope behavior is fundamentally about how the *container* manages instances. There's no Mockito version of this — you need a real `ApplicationContext`.
- Two `getBean(SingletonCounter.class)` calls return the **same** instance: `assertThat(a).isSameAs(b)`.
- Two `getBean(PrototypeCounter.class)` calls return **different** instances: `assertThat(a).isNotSameAs(b)`.

## Imports cheat-sheet

You'll type these often. The IDE auto-imports most of them, but here are the ones you'll see in every file:

```java
// JUnit 5
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

// AssertJ (already a Spring Boot test dep)
import static org.assertj.core.api.Assertions.assertThat;

// Mockito
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

// Spring Test
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
```

## Running tests

```bash
# Run all tests
mvn test

# Run tests in one package
mvn -Dtest='com.learn.spring.ioc.*' test

# Run one test class
mvn -Dtest=GreeterUnitTest test

# Run one specific test method
mvn -Dtest=GreeterUnitTest#hello_returnsExpectedGreeting test
```

In IntelliJ: right-click the test file or method → **Run**.

## When in doubt

If a test fails and the message isn't obvious, paste it into chat and we'll work through it. The error messages from JUnit, Mockito, and Spring Test are all designed to tell you exactly what's missing — reading them carefully is half the skill.

Now go open `src/test/java/com/learn/spring/ioc/GreeterUnitTest.java`.
