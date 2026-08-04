# Spring Core — Hands-on Exercises

Five small exercises that build up the Spring DI / IoC mental model. Each one runs in seconds — type, save, run, observe.

## How to use this folder

The skeleton **code** lives at:
```
src/main/java/com/learn/spring/
├── ioc/        ← Exercise 1
├── di/         ← Exercise 2
├── beans/      ← Exercise 3
├── config/     ← Exercise 4
└── scopes/     ← Exercise 5
```

This **README** lives in `docs/prep/exercises/spring-core/`.

For each exercise:

1. Open the package's files (each has a comment block at the top explaining what to do).
2. Type the implementation where you see `// TODO`.
3. Right-click the `*App.java` file → **Run**.
4. Compare the console output to the **Expected output** in this README.
5. If wrong, re-read the file's comment block and the **Why this matters** below.

You can break things on purpose afterward — that's the point. Comment out an annotation, see the failure mode, learn the error message.

---

## Exercise 1 — `ioc/` — Hello IoC

**Concept:** What does `@Component` do? How does Spring find beans?

**Files:**
- `Greeter.java` — turn this plain class into a Spring-managed bean.
- `HelloIocApp.java` — already complete; runs the context and looks up the bean.

**Expected output:**
```
Hello from Spring!
```

**Why this matters:**
Without `@Component`, Spring's component scan can't find the class, and `ctx.getBean(Greeter.class)` throws `NoSuchBeanDefinitionException`. Try it: comment out `@Component` and re-run — read the exception. That error message is one of the most common ones you'll ever see.

**Try this break-it experiment:**
- Comment out `@Component` → see `NoSuchBeanDefinitionException`.
- Restore `@Component`, then add `@Component` to the same class **twice** by accident → see what happens (Spring tolerates duplicate annotations on the same class — only one bean is registered).

---

## Exercise 2 — `di/` — Constructor injection

**Concept:** How do you inject one bean into another? Why constructor and not field?

**Files:**
- `Notifier.java` — make it a `@Component`.
- `NotificationService.java` — inject `Notifier` via constructor; call it from `notifyUser(...)`.
- `ConstructorDiApp.java` — already complete; runs the demo.

**Expected output:**
```
[Notifier] hello world
```

**Why this matters:**
Constructor injection is the recommended Spring pattern because:
- Dependencies are `final` → guaranteed initialized before use.
- Class can be tested without Spring: `new NotificationService(mockNotifier)`.
- Circular dependencies fail fast at startup instead of mysteriously breaking.
- Single-constructor classes don't even need `@Autowired` since Spring 4.3.

**Try this break-it experiment:**
- Remove the constructor entirely → Spring can't inject → `NullPointerException` when `notifyUser` runs.
- Convert to `@Autowired` field injection (`@Autowired private Notifier notifier;`) → still works, but now the field can't be `final` and the class is harder to test.

---

## Exercise 3 — `beans/` — `@Primary` and `@Qualifier`

**Concept:** Two beans of the same type — how does Spring pick which one to inject?

**Files:**
- `PaymentProcessor.java` — interface, complete.
- `PaypalPaymentProcessor.java` — implement; mark `@Component` and `@Primary`.
- `StripePaymentProcessor.java` — implement; mark `@Component` only (no `@Primary`).
- `CheckoutService.java` — inject **both** processors; one without qualifier (gets `@Primary`), one with `@Qualifier("stripePaymentProcessor")`.
- `MultipleBeansApp.java` — already complete; runs the demo.

**Expected output:**
```
default:  [paypal] charged 100 cents
explicit: [stripe] charged 200 cents
```

**Why this matters:**
- Without `@Primary`, Spring throws `NoUniqueBeanDefinitionException` because it can't decide.
- `@Primary` is the default; `@Qualifier("name")` lets you override per injection point.
- Bean names are derived from class names with the first letter lowercased — `PaypalPaymentProcessor` → `"paypalPaymentProcessor"`.

**Try this break-it experiment:**
- Remove `@Primary` from `PaypalPaymentProcessor`, keep both `@Component`s → application fails to start with `NoUniqueBeanDefinitionException`. Read the message — it tells you exactly what to fix.

---

## Exercise 4 — `config/` — `@Configuration` and `@Bean` methods

**Concept:** How do you register a bean for a class you can't annotate with `@Component`? (Third-party classes, e.g., from a library.)

**Files:**
- `HttpClient.java` — a "third-party" POJO. **Do not** add `@Component` to it.
- `AppConfig.java` — `@Configuration` class with a `@Bean` method that constructs `HttpClient`.
- `Caller.java` — uses the `HttpClient` bean.
- `BeanMethodsApp.java` — already complete; runs the demo.

**Expected output:**
```
GET https://api.example.com/data
```

**Why this matters:**
- `@Component` works only when you control the source.
- `@Bean` lets you register **any** object as a Spring-managed bean, with custom construction logic.
- This is how Spring Boot's auto-configuration creates `DataSource`, `RestTemplate`, `ObjectMapper`, etc. behind the scenes.

**Try this break-it experiment:**
- Remove `@Bean` from the method in `AppConfig` → the `HttpClient` is just a regular method that gets called every time — not a managed bean. `Caller` won't be able to autowire it.

---

## Exercise 5 — `scopes/` — Singleton vs Prototype

**Concept:** What does "singleton" mean in Spring? Why does `prototype` exist?

**Files:**
- `SingletonCounter.java` — default scope (no annotation needed). Add a `count` field and `int next()` that increments and returns.
- `PrototypeCounter.java` — annotate with `@Scope("prototype")`. Same shape as singleton.
- `ScopesApp.java` — already complete; gets each bean **twice** from the context and calls `next()` four times.

**Expected output:**
```
SingletonCounter: 1
SingletonCounter: 2  ← same instance, count keeps going
SingletonCounter: 3
SingletonCounter: 4

PrototypeCounter: 1  ← fresh instance each lookup
PrototypeCounter: 2  ← same lookup, same instance
PrototypeCounter: 1  ← second lookup → fresh instance, count resets
PrototypeCounter: 2
```

**Why this matters:**
- **Singleton** is Spring's default: one instance per `ApplicationContext`. 99% of your service / repository / controller beans should be singleton — they're stateless.
- **Prototype** = a brand-new instance every time the bean is requested. Useful for stateful objects (a builder, a per-request handler), but gotcha: when injected into a singleton, the singleton holds the SAME prototype reference for its whole lifetime.

**Try this break-it experiment:**
- Inject `PrototypeCounter` into a singleton service via constructor → the prototype is resolved once at construction, and you'll always get the same instance. To get a fresh prototype each call, inject `ObjectProvider<PrototypeCounter>` and call `.getObject()`.

---

## After the 5 exercises

If you want more practice, ask me to add:
- `@PostConstruct` / `@PreDestroy` lifecycle hooks
- `@Profile` for environment-specific beans
- Circular dependencies — see them fail, then fix without `@Lazy`
- `@Lazy` to defer expensive bean creation
- A simple `@Around` AOP aspect for method timing

For now, focus on these five. They cover ~80% of the DI / IoC questions you'll get on Tuesday.

---

## How to run any exercise

From IntelliJ: open the `*App.java` for the exercise → right-click → **Run**.

From the command line, after typing your implementations:
```bash
mvn -q -pl . compile
mvn -q exec:java -Dexec.mainClass="com.learn.spring.ioc.HelloIocApp"
```
(Replace the package and class name for whichever exercise you're running.)
