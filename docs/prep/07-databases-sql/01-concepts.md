# 07 — Databases & SQL: Concepts

## What This Topic Covers
- Joins and SQL fundamentals
- Indexes — types, composite, leftmost-prefix rule, when NOT to index
- ACID and isolation levels (deep)
- MVCC and how Postgres handles concurrency
- Optimistic vs pessimistic locking
- Query execution and EXPLAIN
- N+1 detection and fixing
- Connection pooling

Read time: ~40 min.

---

## 1. Joins — The Four Types

```
Customers          Orders
  id  name           id  customer_id  amount
  1   Alice          10  1            100
  2   Bob            11  1            200
  3   Carol          12  3            150
                     13  NULL         300

INNER JOIN ON Customers.id = Orders.customer_id:
  Alice 10 100
  Alice 11 200
  Carol 12 150

LEFT JOIN (all customers, matched orders, NULL where no match):
  Alice 10 100
  Alice 11 200
  Bob   NULL NULL
  Carol 12 150

RIGHT JOIN (all orders, matched customers):
  Alice 10 100
  Alice 11 200
  Carol 12 150
  NULL  13 300

FULL OUTER JOIN (all from both sides):
  Alice 10 100
  Alice 11 200
  Bob   NULL NULL
  Carol 12 150
  NULL  13 300
```

**In practice:**
- INNER JOIN — most common
- LEFT JOIN — common ("give me all customers; show their orders if any")
- RIGHT JOIN — rare; people usually rewrite as LEFT
- FULL OUTER — rare

---

## 2. Indexes — The Foundation of Query Performance

### B-tree Index (the default)

A self-balancing tree allowing O(log n) lookup. Used for:
- Equality: `WHERE id = 42`
- Range: `WHERE created_at > '2024-01-01'`
- ORDER BY (sorted traversal)
- LIKE 'prefix%' (but NOT 'prefix%suffix' — wildcard prefix breaks index)

Most queries you write benefit from a B-tree on the filtered/joined columns.

### Composite Indexes — Leftmost-Prefix Rule

```sql
CREATE INDEX idx_customer_loc ON customers(country, city, zip);
```

This index helps queries with WHERE clauses that include the **leftmost columns**:
- `WHERE country = ?` ✓
- `WHERE country = ? AND city = ?` ✓
- `WHERE country = ? AND city = ? AND zip = ?` ✓
- `WHERE city = ?` ✗ (doesn't start with country)
- `WHERE country = ? AND zip = ?` ⚠ (uses index for country only)

**Order columns by selectivity AND query pattern.** Most-filtered columns first.

### Covering Indexes

An index that contains ALL columns needed by a query — DB can answer from the index alone, never touching the table:

```sql
CREATE INDEX idx_customer_email_name ON customers(email) INCLUDE (name);
-- Postgres syntax. MySQL has different syntax.

SELECT name FROM customers WHERE email = ?;
-- Resolves entirely from the index — "index-only scan"
```

Powerful for hot read paths. Cost: bigger index, slower writes.

### When NOT to add an index

- Tiny tables (sequential scan is faster than index lookup)
- Columns rarely filtered or joined
- Highly skewed columns where 99% have the same value (`is_deleted` boolean)
- Write-heavy tables where index update cost exceeds read benefit

**Every index is updated on every INSERT/UPDATE/DELETE.** Indexes are not free.

### Other index types

| Type | When |
|---|---|
| **Hash** | Equality only — faster point lookups, can't do range |
| **Full-text** (GIN/GiST in Postgres) | Word search, fuzzy matching |
| **Spatial / geographic** | GIS queries |
| **Partial** | Index only rows matching a predicate (Postgres-specific) |

---

## 3. ACID — Transactions

Four guarantees:

- **Atomicity** — all-or-nothing. Either all writes commit, or none do.
- **Consistency** — transactions move the DB from one valid state to another. Constraints, FKs, triggers enforced.
- **Isolation** — concurrent transactions don't interfere (controlled by isolation level).
- **Durability** — once committed, persists across crashes (Write-Ahead Log).

---

## 4. Isolation Levels — Deep

Four standard isolation levels, each preventing more anomalies:

| Level | Dirty read | Non-repeatable read | Phantom read |
|---|---|---|---|
| **READ UNCOMMITTED** | Possible | Possible | Possible |
| **READ COMMITTED** | Prevented | Possible | Possible |
| **REPEATABLE READ** | Prevented | Prevented | Possible (in standard SQL; Postgres prevents it via MVCC) |
| **SERIALIZABLE** | Prevented | Prevented | Prevented |

**Postgres default**: READ COMMITTED.
**MySQL InnoDB default**: REPEATABLE READ.

### The three anomalies

**Dirty read**: Tx A reads row X. Tx B updates X. Tx A reads X again, sees B's change. B then ROLLS BACK. A acted on data that never really existed.

**Non-repeatable read**: Tx A reads row X. Tx B updates X and commits. Tx A re-reads X — value changed within the same transaction.

**Phantom read**: Tx A queries `SELECT * WHERE status='ACTIVE'` — gets 10 rows. Tx B inserts a new ACTIVE row and commits. Tx A re-queries — gets 11 rows ("phantom" appeared).

### Override the default when

- Financial transactions (need REPEATABLE READ or SERIALIZABLE for transfers)
- Inventory management with race-prone reads ("how much is left?")
- Auditing reports needing consistent snapshot

```java
@Transactional(isolation = Isolation.REPEATABLE_READ)
public void transferFunds(...) { ... }
```

Higher isolation = more locks/resources = lower throughput. Default is usually fine.

---

## 5. MVCC — Multi-Version Concurrency Control

How Postgres (and others) achieve high concurrency:

**Each row has hidden version metadata.** Writers don't block readers; readers don't block writers. Each transaction sees a "snapshot" of the DB as of when the tx started.

```
Initial: customer 42, balance=100
  Tx A starts, reads balance=100
  Tx B starts (also reads 100)
  Tx B updates balance=120 and commits
  Tx A re-reads — STILL sees 100 (its snapshot)
  Tx A commits

Tx C starts, reads balance=120
```

Cost: old row versions accumulate; need periodic cleanup (Postgres `VACUUM`, MySQL purge).

---

## 6. Optimistic vs Pessimistic Locking

How do you handle two transactions trying to modify the same row?

### Optimistic (assume conflicts are rare)
Add a `version` column. On update:
```sql
UPDATE accounts SET balance=120, version=version+1
WHERE id=42 AND version=:expected
-- If 0 rows updated → conflict; throw and retry
```

In JPA: `@Version` annotation:
```java
@Entity
public class Account {
    @Version
    private int version;
    // ... fields
}
```
Hibernate auto-handles the SQL. Throws `OptimisticLockingException` on conflict.

**Best for**: read-heavy workloads where conflicts are rare. Application retries.

### Pessimistic (take a lock upfront)
```sql
SELECT * FROM accounts WHERE id=42 FOR UPDATE;
-- Holds row-level lock until commit
```

Other transactions block on this row until you commit. Strong consistency, but throughput suffers.

In JPA:
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT a FROM Account a WHERE a.id = :id")
Account findForUpdate(Long id);
```

**Best for**: high-contention / financial / inventory operations where retry is expensive.

---

## 7. EXPLAIN — Reading Query Plans

Always check what the optimizer chose:

```sql
EXPLAIN ANALYZE
SELECT * FROM orders WHERE customer_id = 42 AND status = 'ACTIVE';

  QUERY PLAN
  -----------
  Index Scan using idx_orders_customer_status on orders
    (cost=0.42..8.45 rows=10 width=128)
    (actual time=0.012..0.034 rows=8 loops=1)
    Index Cond: ((customer_id = 42) AND (status = 'ACTIVE'))
  Planning Time: 0.123 ms
  Execution Time: 0.052 ms
```

### What to look for

| Plan operation | Meaning |
|---|---|
| **Seq Scan** | Full table scan — bad on large tables |
| **Index Scan** | Walks the index, fetches matching rows |
| **Index-Only Scan** | Answers entirely from index (covering) — best |
| **Bitmap Heap Scan** | Bulk index → row fetch (good for many matches) |
| **Hash Join** | Hashes one table, probes with the other (good for large joins) |
| **Nested Loop Join** | Iterates outer, looks up each in inner (good when outer is small + inner indexed) |
| **Sort** | Explicit sort step — costly if not via an index |

### EXPLAIN ANALYZE vs EXPLAIN

`EXPLAIN` — shows the planned strategy.
`EXPLAIN ANALYZE` — actually runs the query and shows real timings. Use for performance diagnosis.

---

## 8. The N+1 Query Problem (Repeat from JPA topic, but DB-relevant)

Loading N parent rows triggers N additional queries to load each parent's children. Fixes:
1. `JOIN FETCH` (JPQL)
2. `@EntityGraph`
3. `@BatchSize` (lazy but batched)

This is one of the most-asked DB-related JPA questions. Always have an answer.

---

## 9. Slow Query Diagnostic Steps

When a query is slow:
1. `EXPLAIN ANALYZE` — find the bad step
2. Are the right indexes present? Add or fix.
3. Are statistics up to date? Run `ANALYZE` (Postgres) or `ANALYZE TABLE` (MySQL).
4. Is the query selective enough? `SELECT *` on a 10M-row table without WHERE is fundamentally slow.
5. Check for N+1 from ORM lazy loading.
6. Connection pool exhausted?
7. Locks held by another transaction?
8. Need denormalization or materialized view for this access pattern?

---

## 10. Connection Pooling

Each DB connection is expensive (TCP, auth handshake, server-side memory). A pool keeps a set of open connections, lent out to threads.

**HikariCP** is Spring Boot's default — fastest, lightweight.

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20      # max concurrent connections
      minimum-idle: 5             # keep at least this many warm
      connection-timeout: 30000   # ms to wait for a free connection
      idle-timeout: 600000        # close idle connections after 10 min
      max-lifetime: 1800000       # max age of any connection (30 min)
```

### Sizing rule of thumb
- Old: `connections = (core_count * 2) + spindle_count`
- Modern: start with `core_count * 2` and tune via load testing
- **Smaller pools usually win.** Too many connections cause DB-side contention.

If you have 20 app pods × 50 connections each = 1000 DB connections. Most DBs can't handle that. Reduce pool size before scaling pods.

---

## 11. Pagination at the SQL Level

### Offset-based
```sql
SELECT * FROM customers ORDER BY id LIMIT 20 OFFSET 1000;
```
DB fetches 1020 rows, discards 1000. Slow on deep pages.

### Cursor-based
```sql
SELECT * FROM customers WHERE id > :lastSeenId ORDER BY id LIMIT 20;
```
Uses index directly. O(log n) regardless of depth.

For UIs that need "page 1000", cursor doesn't fit (can't compute "page 1000" without walking). Use offset for shallow paging, cursor for deep / infinite scroll.

---

## 12. Common SQL Performance Pitfalls

### Implicit type conversion breaks indexes
```sql
SELECT * FROM users WHERE phone = 5551234567;
-- phone is VARCHAR; conversion to numeric prevents index use
```
Match types: `WHERE phone = '5551234567'`.

### Functions on indexed columns break indexes
```sql
SELECT * FROM users WHERE LOWER(email) = 'alice@x.com';
-- The index on email is unused
```
Fix: use a functional index (`CREATE INDEX ON users (LOWER(email))`) or store data lowercase.

### Wildcard prefix in LIKE
```sql
WHERE name LIKE '%Alice%'   -- can't use index
WHERE name LIKE 'Alice%'    -- can use index
```

### N+1 from ORM (covered above)

### `SELECT *` in production
- Loads more data than you need
- Defeats covering indexes
- Breaks if column added (extra mapping work)

Always select specific columns.

---

## 13. Tying Back to Your Daily Work at Evernorth

You said: "I have experience working with different databases including Oracle, MySQL, PostgreSQL, and MongoDB."

Be ready for:
- "Walk me through optimizing a slow report query" → EXPLAIN ANALYZE flow
- "How would you handle a high-contention update?" → optimistic vs pessimistic locking
- "What's an N+1 query and how have you fixed it?" → JOIN FETCH, @EntityGraph
- "Default isolation in Postgres? Why might you bump it up?" → READ COMMITTED; bump for financial transfers

---

## 14. Test Your Understanding

1. Four join types and what each returns?
2. Composite index leftmost-prefix rule — give an example.
3. Three reasons NOT to add an index?
4. Difference between dirty read, non-repeatable read, phantom read?
5. Postgres default isolation? MySQL InnoDB?
6. Optimistic vs pessimistic locking — when each?
7. What does `EXPLAIN ANALYZE` show that `EXPLAIN` doesn't?
8. Three ways to fix N+1?

---

## Next

Drill `02-qa.md`. Then move to topic 8 (Security/OAuth/Okta).
