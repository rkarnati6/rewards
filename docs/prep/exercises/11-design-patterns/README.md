# Topic 11 — Design Patterns: Hands-on

Four pattern exercises in plain Java (no Spring). Quick to implement; meant to refresh the patterns you'd talk about in interview answers.

## The four patterns

| Pattern | Folder | Real Spring example |
|---|---|---|
| Strategy | `strategy/` | `PasswordEncoder`, `Resilience4j` retry policies |
| Template Method | `template/` | Spring's `JdbcTemplate`, `RestTemplate`, JMS templates |
| Adapter | `adapter/` | `Arrays.asList()`, Spring's `HandlerAdapter`s |
| Builder | `builder/` | `UriComponentsBuilder`, `ResponseEntity.status(...).body(...)` |

## Run each

Each pattern has a `*Demo.java` with `main`. Right-click → Run.

```bash
mvn -q exec:java -Dexec.mainClass="com.learn.patterns.strategy.StrategyDemo"
mvn -q exec:java -Dexec.mainClass="com.learn.patterns.template.TemplateDemo"
mvn -q exec:java -Dexec.mainClass="com.learn.patterns.adapter.AdapterDemo"
mvn -q exec:java -Dexec.mainClass="com.learn.patterns.builder.BuilderDemo"
```

## Why this matters for the panel

Every senior interview asks "What design patterns have you used?" The good answer isn't a Wikipedia recital — it's: *"Strategy is in our code as a `PaymentProcessor` interface with `Stripe` and `Paypal` implementations. Spring picks the right one via `@Qualifier`."* — concrete, with the tech stack.

These four are the most-cited because they map cleanly to Spring framework patterns.
