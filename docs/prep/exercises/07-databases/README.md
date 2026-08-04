# Topic 07 — Databases & SQL: Hands-on

Demonstrates `JdbcTemplate` (lower-level than JPA) for when you need direct SQL — common in legacy migration scenarios.

## Files

```
src/main/java/com/learn/jdbc/
├── JdbcApp.java               (bootstrap with H2 setup)
└── ProductDao.java            ← TODO  (queryForObject, query, update)
```

## Why this matters

You mentioned "Spring JDBC" in your stack. The panel may ask "when do you use JdbcTemplate vs Spring Data JPA?":
- **JdbcTemplate** — direct SQL, low-level, perf-critical. Useful when JPA is overkill or you're migrating from raw JDBC.
- **Spring Data JPA** — repository abstraction, less code, easier to maintain. Default for new code.

## Run

```bash
mvn -q exec:java -Dexec.mainClass="com.learn.jdbc.JdbcApp"
```

Expected:
```
Inserted 3 products
Find by id 1: Hammer (1999c)
All in-stock products: [Hammer, Drill]
Total value of inventory: 7997 cents
Updated 1 row(s) — set Drill to 0 stock
After update, in-stock: [Hammer]
```
