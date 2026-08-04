# Database — Technical Interview Questions

A comprehensive bank of database/SQL/JPA questions for a Java + Web API developer interview. Covers SQL fundamentals through advanced topics (transactions, isolation, indexes, locking) and the Java-side concerns (JDBC, JPA, Hibernate, connection pooling).

---

## Sections

1. [Database fundamentals](#1-database-fundamentals)
2. [Keys, constraints, and integrity](#2-keys-constraints-and-integrity)
3. [Normalization](#3-normalization)
4. [SQL — DDL, DML, DCL, TCL](#4-sql--ddl-dml-dcl-tcl)
5. [SELECT — filtering, grouping, ordering](#5-select--filtering-grouping-ordering)
6. [Joins](#6-joins)
7. [Subqueries and derived tables](#7-subqueries-and-derived-tables)
8. [Aggregations and window functions](#8-aggregations-and-window-functions)
9. [Indexes](#9-indexes)
10. [Transactions and ACID](#10-transactions-and-acid)
11. [Isolation levels and concurrency anomalies](#11-isolation-levels-and-concurrency-anomalies)
12. [Locking — optimistic and pessimistic](#12-locking--optimistic-and-pessimistic)
13. [Views, stored procedures, triggers](#13-views-stored-procedures-triggers)
14. [Performance tuning and explain plans](#14-performance-tuning-and-explain-plans)
15. [JDBC basics](#15-jdbc-basics)
16. [Connection pooling](#16-connection-pooling)
17. [JPA and Hibernate](#17-jpa-and-hibernate)
18. [Spring Data JPA repository concerns](#18-spring-data-jpa-repository-concerns)
19. [Schema migrations](#19-schema-migrations)
20. [SQL vs NoSQL](#20-sql-vs-nosql)
21. [Database design — common interview prompts](#21-database-design--common-interview-prompts)
22. [Common gotchas](#22-common-gotchas)

---

## 1. Database fundamentals

**Q1. What is a database, and what's a DBMS?**
A **database** is an organized collection of related data. A **DBMS (Database Management System)** is the software that lets you create, query, and manage that data — Oracle, PostgreSQL, MySQL, SQL Server, etc.

**Q2. RDBMS vs DBMS?**
A **relational** DBMS (RDBMS) stores data in tables with rows and columns and uses SQL. A general DBMS includes non-relational designs too — document, key-value, graph, time-series.

**Q3. Schema, table, row, column?**
- **Schema** — a logical namespace containing tables, views, procedures.
- **Table** — a 2-D collection of rows and columns representing one entity type.
- **Row (tuple/record)** — one entity instance.
- **Column (attribute/field)** — one named property with a type.

**Q4. What does "tuple" mean in a relational DB?**
A row. Strictly, an unordered set of (attribute, value) pairs.

**Q5. What is a relation in relational theory?**
A table. The "relations" in RDBMS refer to the table itself, not relationships between tables.

**Q6. What is metadata?**
Data about data — column types, table schemas, indexes, constraints. Stored in the **system catalog** (e.g., Postgres `pg_catalog`, MySQL `INFORMATION_SCHEMA`).

---

## 2. Keys, constraints, and integrity

**Q7. Primary key vs unique key?**
- **Primary key** — uniquely identifies a row. Cannot be NULL. Only one per table.
- **Unique key (constraint)** — values must be unique. Allows one (or implementation-dependent) NULL. Many per table.

**Q8. Composite key?**
A primary or unique key made of more than one column: `PRIMARY KEY (order_id, line_number)`.

**Q9. Foreign key?**
A column (or set of columns) that references the primary key of another table — enforcing referential integrity. With `ON DELETE CASCADE`, deleting the parent removes the children. With `ON DELETE SET NULL`, the child's FK becomes NULL.

**Q10. Surrogate vs natural key?**
- **Natural** — has business meaning (`email`, `ssn`).
- **Surrogate** — system-generated, no meaning (`id BIGSERIAL`, UUID).

Surrogate is usually safer — natural keys can change (people change emails) and break joins.

**Q11. Constraints supported in SQL?**
- `NOT NULL` — value required.
- `UNIQUE` — no duplicates.
- `PRIMARY KEY` — `UNIQUE` + `NOT NULL`.
- `FOREIGN KEY` — referential integrity.
- `CHECK` — boolean expression must hold (`CHECK (amount > 0)`).
- `DEFAULT` — value if not provided.

**Q12. Referential integrity?**
The rule that every FK value must reference an existing PK value in the parent table (or be NULL). Enforced by the DBMS — orphan rows are rejected.

**Q13. What is a candidate key?**
Any column or combination of columns that could uniquely identify a row. The primary key is one of the candidate keys; the others remain "candidates."

**Q14. Super key?**
Any set of columns that uniquely identifies rows, even if it includes redundant columns. Every candidate key is a super key, but not the other way round.

---

## 3. Normalization

**Q15. What is normalization, and why?**
The process of organizing tables to **reduce redundancy** and avoid anomalies (insert/update/delete). You split data into smaller, related tables.

**Q16. The normal forms?**

| NF | Rule |
|---|---|
| **1NF** | Atomic columns (no arrays/lists/repeating groups), unique rows. |
| **2NF** | 1NF + every non-key attribute depends on the **whole** primary key (only matters with composite keys). |
| **3NF** | 2NF + no transitive dependencies (non-key columns depend only on the key, not on other non-key columns). |
| **BCNF** | Stronger 3NF — every determinant must be a candidate key. |

**Q17. Why de-normalize?**
For read performance. Joining many tables hurts at scale; precomputing redundant data (e.g., a "totalAmount" on the order) avoids joins. Trade-off: you must keep the redundant copy in sync.

**Q18. What's an update anomaly?**
A consequence of redundancy: you have to update the same data in many rows, and missing one leaves the DB inconsistent.

**Q19. Insert and delete anomalies?**
- **Insert** — can't add data because related data isn't ready (e.g., can't insert a course without students if students/courses share a table).
- **Delete** — deleting one row inadvertently removes information you needed (the last student for a course also removes the course).

---

## 4. SQL — DDL, DML, DCL, TCL

**Q20. The four SQL command categories?**

| Category | Commands | Purpose |
|---|---|---|
| **DDL** (Data Definition) | `CREATE`, `ALTER`, `DROP`, `TRUNCATE` | Schema changes |
| **DML** (Data Manipulation) | `SELECT`, `INSERT`, `UPDATE`, `DELETE`, `MERGE` | Row manipulation |
| **DCL** (Data Control) | `GRANT`, `REVOKE` | Permissions |
| **TCL** (Transaction Control) | `COMMIT`, `ROLLBACK`, `SAVEPOINT` | Transaction boundaries |

**Q21. `DELETE` vs `TRUNCATE` vs `DROP`?**
- `DELETE` — DML, removes rows by `WHERE` clause, fires triggers, can be rolled back, slower for big tables.
- `TRUNCATE` — DDL, removes all rows, much faster, no `WHERE`, usually can't be rolled back, resets identity counters.
- `DROP` — DDL, removes the table itself.

**Q22. Difference between `WHERE` and `HAVING`?**
- `WHERE` filters **rows** before grouping.
- `HAVING` filters **groups** (after `GROUP BY`).

```sql
SELECT customer_id, SUM(amount)
FROM transactions
WHERE date >= '2026-01-01'         -- filters rows
GROUP BY customer_id
HAVING SUM(amount) > 1000;         -- filters groups
```

**Q23. Order of clauses vs order of execution?**
Written: `SELECT … FROM … WHERE … GROUP BY … HAVING … ORDER BY … LIMIT …`
Executed (logically): `FROM → WHERE → GROUP BY → HAVING → SELECT → ORDER BY → LIMIT`.

This is why you can use a column alias in `ORDER BY` but **not** in `WHERE`.

**Q24. NULL behavior?**
`NULL` means "unknown." Comparisons against NULL return UNKNOWN — neither true nor false. So `WHERE x = NULL` is wrong; use `WHERE x IS NULL`. Aggregations like `COUNT(col)` skip nulls; `COUNT(*)` doesn't.

**Q25. `IN` vs `EXISTS`?**
Both filter "exists in subquery." `EXISTS` short-circuits at the first match and often optimizes better with correlated subqueries. `IN` is simpler when the list is small or non-correlated.

**Q26. `UNION` vs `UNION ALL`?**
- `UNION` — combines results, **removes duplicates**.
- `UNION ALL` — combines, keeps duplicates. Faster (no dedup).

**Q27. `LIKE` vs full-text search?**
`LIKE 'foo%'` uses an index if the wildcard is at the end. `LIKE '%foo'` typically doesn't. For real text search (relevance, stemming, fuzzy match), use a full-text index (`tsvector` in Postgres, `MATCH...AGAINST` in MySQL, or Elasticsearch).

**Q28. What does `LIMIT` / `OFFSET` do? Any caveat?**
`LIMIT n OFFSET m` returns at most `n` rows starting after the first `m`. **Always pair with `ORDER BY`** — without it, the order is unspecified and may differ between calls. Large `OFFSET` values are slow because the DB still scans the skipped rows; for big paginations, use cursor pagination (keyset).

---

## 5. SELECT — filtering, grouping, ordering

**Q29. `DISTINCT` — what it does, performance?**
Removes duplicate rows. The DB usually sorts or hashes to identify duplicates → expensive on large sets. Often you can avoid it with proper joins or a `GROUP BY`.

**Q30. `GROUP BY` rules?**
Every column in the SELECT must either be in `GROUP BY` or wrapped in an aggregate. Postgres enforces this strictly; MySQL historically didn't (now stricter under `ONLY_FULL_GROUP_BY`).

**Q31. `ORDER BY NULLS FIRST | NULLS LAST`?**
Controls null ordering (Postgres standard). MySQL: `ORDER BY x IS NULL, x` to push nulls last.

**Q32. `CASE` expression?**
SQL's conditional:
```sql
SELECT name,
       CASE WHEN amount > 100 THEN 'big' WHEN amount > 50 THEN 'medium' ELSE 'small' END AS tier
FROM transactions;
```

---

## 6. Joins

**Q33. The join types?**

```
INNER JOIN       — only matching rows from both tables
LEFT  OUTER JOIN — all from left, matched (or NULL) from right
RIGHT OUTER JOIN — all from right, matched (or NULL) from left
FULL  OUTER JOIN — all rows from both, NULL where unmatched
CROSS JOIN       — Cartesian product (every left row × every right row)
SELF  JOIN       — a table joined with itself
NATURAL JOIN     — auto-joins on columns with the same name (avoid — fragile)
```

**Q34. INNER JOIN vs OUTER JOIN — concrete?**
```sql
-- All customers and their orders (only customers who have orders)
SELECT c.name, o.id
FROM customers c
INNER JOIN orders o ON o.customer_id = c.id;

-- All customers, even those with no orders (orders columns NULL)
SELECT c.name, o.id
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id;
```

**Q35. Self-join example?**
"Find all employees and their managers" where `manager_id` is also a row in the same table:
```sql
SELECT e.name AS employee, m.name AS manager
FROM employees e
LEFT JOIN employees m ON m.id = e.manager_id;
```

**Q36. CROSS JOIN — when is it useful?**
Generating combinations: every product × every region for a sparse-matrix report. Most other times it's a bug (forgot the join condition).

**Q37. Why are `ON` and `WHERE` different in OUTER JOINs?**
`ON` filters the join; `WHERE` filters the result. With LEFT JOIN, putting a right-table predicate in `ON` keeps the unmatched left rows; in `WHERE` it filters them out, effectively turning it into INNER JOIN.

**Q38. JPA `JOIN` vs `JOIN FETCH`?**
- `JOIN` — used to filter or constrain. The associated entity is *not* eagerly initialized (still LAZY).
- `JOIN FETCH` — eagerly fetches the associated entity in the same SQL — fixes N+1.

---

## 7. Subqueries and derived tables

**Q39. Subquery types?**
- **Scalar** — returns one value, used in SELECT or WHERE.
- **Row** — returns one row; rare in practice.
- **Table** — returns multiple rows, used in `IN`, `EXISTS`, or as a derived table in `FROM`.
- **Correlated** — references the outer query (`WHERE EXISTS (SELECT 1 FROM x WHERE x.id = outer.id)`).

**Q40. Common Table Expressions (CTE / `WITH`)?**
A named subquery for readability and reuse:
```sql
WITH big_customers AS (
    SELECT customer_id FROM orders GROUP BY customer_id HAVING SUM(amount) > 10000
)
SELECT c.* FROM customers c JOIN big_customers b ON b.customer_id = c.id;
```

CTEs can be **recursive** (`WITH RECURSIVE`) — used for tree traversals, hierarchical queries.

**Q41. Window functions?**
Compute aggregates over a "window" of rows without collapsing them:
```sql
SELECT id, customer_id, amount,
       SUM(amount) OVER (PARTITION BY customer_id) AS customer_total,
       ROW_NUMBER() OVER (PARTITION BY customer_id ORDER BY date) AS seq_no
FROM transactions;
```

Common: `ROW_NUMBER`, `RANK`, `DENSE_RANK`, `LAG`, `LEAD`, `SUM/AVG/COUNT OVER (...)`.

---

## 8. Aggregations and window functions

**Q42. Aggregate functions?**
`COUNT`, `SUM`, `AVG`, `MIN`, `MAX`, `STRING_AGG`/`GROUP_CONCAT`. NULLs are skipped (except `COUNT(*)`).

**Q43. `COUNT(*)` vs `COUNT(col)` vs `COUNT(DISTINCT col)`?**
- `COUNT(*)` — total rows.
- `COUNT(col)` — non-null `col` values.
- `COUNT(DISTINCT col)` — unique non-null values.

**Q44. Find the second-highest salary?**
```sql
-- Window function (clean):
SELECT name, salary
FROM (
  SELECT name, salary, DENSE_RANK() OVER (ORDER BY salary DESC) AS rnk
  FROM employees
) ranked
WHERE rnk = 2;

-- Subquery:
SELECT MAX(salary) FROM employees WHERE salary < (SELECT MAX(salary) FROM employees);
```

`DENSE_RANK` handles ties correctly; `MAX < MAX` is awkward when ties exist.

---

## 9. Indexes

**Q45. What is an index?**
A separate data structure that speeds up reads at the cost of slower writes and extra storage. Most are **B-trees** (balanced trees with sorted keys); hash and bitmap indexes also exist.

**Q46. When does an index help?**
- Equality predicates: `WHERE customer_id = 42`.
- Range scans: `WHERE date BETWEEN ? AND ?`.
- Sort/order: `ORDER BY indexed_col`.
- Joins on the indexed column.
- Covering queries (the index contains all selected columns — no table lookup).

**Q47. When does an index hurt?**
- Heavy write tables — every insert/update/delete must update the index.
- Low-cardinality columns (`gender`, `is_active`) — the index doesn't filter much; the optimizer often skips it.
- Functions on the column: `WHERE LOWER(name) = 'alice'` won't use a regular index on `name` — needs a functional index.
- Wildcard prefix: `LIKE '%foo'` skips B-tree indexes.

**Q48. Composite index — column order matters?**
Yes. An index on `(a, b, c)` supports queries filtering on:
- `a` alone
- `a, b`
- `a, b, c`

It does **not** support `b` alone or `c` alone (left-most prefix rule).

**Q49. Clustered vs non-clustered index?**
- **Clustered** — defines the physical row order. One per table. In MySQL InnoDB the primary key is clustered. Postgres has `CLUSTER` but rows aren't kept in cluster order automatically.
- **Non-clustered (secondary)** — separate structure pointing back to the row. Many per table.

**Q50. Unique index?**
An index that also enforces uniqueness. Created automatically for PRIMARY KEY and UNIQUE constraints.

**Q51. Covering index?**
An index that contains all the columns the query needs, so the DB never has to read the table itself. Massive perf win for frequent read queries. In Postgres, use `INCLUDE`:
```sql
CREATE INDEX idx_email ON users(email) INCLUDE (name, created_at);
```

**Q52. What's a partial / filtered index?**
An index over a subset of rows:
```sql
CREATE INDEX idx_active ON users(email) WHERE deleted_at IS NULL;
```

Smaller, faster, useful when most queries hit a known subset.

**Q53. Why doesn't my query use the index?**
Common causes:
- Function applied to the column (`LOWER(...)`).
- Type coercion (`WHERE id = '42'` if `id` is integer).
- `OR` predicates that span unindexed columns.
- Stale statistics — run `ANALYZE`.
- Optimizer thinks a scan is cheaper (small table; result set is most of the rows).

Use `EXPLAIN` to verify.

---

## 10. Transactions and ACID

**Q54. What is a transaction?**
A unit of work that the DB treats atomically. Either all its statements commit, or none do.

**Q55. ACID properties?**
- **Atomicity** — all-or-nothing.
- **Consistency** — the DB moves from one valid state to another (constraints hold).
- **Isolation** — concurrent transactions appear to run serially (to varying degrees, controlled by isolation level).
- **Durability** — committed data survives crashes (typically via WAL — write-ahead log).

**Q56. Commit and rollback?**
- `COMMIT` — persist all changes since the transaction began.
- `ROLLBACK` — undo all changes.

**Q57. Savepoint?**
A named point inside a transaction; you can `ROLLBACK TO savepoint_name` to undo just to that point without ending the transaction.

**Q58. Auto-commit?**
Each statement runs in its own implicit transaction and commits immediately. Default in JDBC unless you call `connection.setAutoCommit(false)`.

---

## 11. Isolation levels and concurrency anomalies

**Q59. The four standard isolation levels?**

| Level | Dirty Read | Non-Repeatable Read | Phantom Read |
|---|:-:|:-:|:-:|
| READ UNCOMMITTED | possible | possible | possible |
| READ COMMITTED   | prevented | possible | possible |
| REPEATABLE READ  | prevented | prevented | possible (allowed by spec; some DBs prevent it) |
| SERIALIZABLE     | prevented | prevented | prevented |

**Q60. The three anomalies?**
- **Dirty read** — read uncommitted changes from another transaction (which might roll back).
- **Non-repeatable read** — same row, read twice in one transaction, returns different values because another transaction committed an update in between.
- **Phantom read** — same query, run twice, returns a different *set* of rows because another transaction inserted/deleted matching rows.

**Q61. Defaults?**
- **Postgres** default: READ COMMITTED.
- **MySQL InnoDB** default: REPEATABLE READ.
- **Oracle** default: READ COMMITTED.
- **SQL Server** default: READ COMMITTED.

**Q62. SERIALIZABLE — why don't we always use it?**
Stronger isolation = more locking or more retries. Performance drops under contention; you'd need to handle serialization-failure errors and retry. Use it where correctness demands it (financial reconciliation, inventory).

**Q63. What is "lost update"?**
Two transactions read the same value, both compute a new value, both write — the later write wins, the earlier is lost. Not in the standard anomaly list but very real. Prevent with **optimistic locking** (`@Version`) or `SELECT … FOR UPDATE`.

---

## 12. Locking — optimistic and pessimistic

**Q64. Pessimistic locking?**
"Lock now; assume conflict." Use `SELECT ... FOR UPDATE` to lock rows for the duration of the transaction. Other readers attempting to update wait.

```sql
BEGIN;
SELECT * FROM accounts WHERE id = 1 FOR UPDATE;
-- ...modify and write...
COMMIT;
```

JPA equivalent:
```java
em.find(Account.class, id, LockModeType.PESSIMISTIC_WRITE);
```

**Q65. Optimistic locking?**
"Don't lock; check at write." Add a `version` column. On update, include `WHERE id = ? AND version = ?`. If 0 rows updated, somebody else won — throw `OptimisticLockException`.

JPA:
```java
@Version
private int version;
```

Hibernate adds the version check to UPDATE automatically.

**Q66. When to use which?**
- **Optimistic** — read-mostly workloads, low contention. Cheaper, scales well.
- **Pessimistic** — high-contention writes where retries are expensive (e.g., physical inventory).

**Q67. Row-level vs table-level locking?**
- **Row-level** — only the affected rows are locked (most modern DBs).
- **Table-level** — locks the whole table; older or coarse-grained engines (MyISAM in MySQL).

InnoDB and Postgres do row-level locking via MVCC.

**Q68. What is MVCC?**
Multi-Version Concurrency Control. Each write creates a new version of the row tagged with the transaction. Readers see the version visible at their snapshot — no read locks needed. Used by Postgres, MySQL InnoDB, Oracle.

**Q69. What's a deadlock in DB?**
Transaction A holds lock 1, wants lock 2. Transaction B holds lock 2, wants lock 1. The DB detects the cycle and **aborts one** (deadlock victim) — application receives an error and should retry.

**Q70. How do you avoid deadlocks?**
- Always acquire locks in the same global order.
- Keep transactions short.
- Use the lowest isolation level your correctness allows.
- Use optimistic locking when possible.

---

## 13. Views, stored procedures, triggers

**Q71. What is a view?**
A named query — a virtual table:
```sql
CREATE VIEW active_customers AS
SELECT * FROM customers WHERE deleted_at IS NULL;
```

Used for security (hide sensitive columns), encapsulation, or simplifying complex queries.

**Q72. Materialized view?**
A view whose results are physically stored. Faster to query, but stale until refreshed (`REFRESH MATERIALIZED VIEW`).

**Q73. Stored procedure vs function?**
- **Function** — returns a value, used inside a query (`SELECT my_fn(x)`).
- **Stored procedure** — performs actions (DML, control flow), called with `CALL` or `EXEC`. Doesn't have to return.

Pros: encapsulate complex logic, reduce network round-trips, can be permission-scoped.
Cons: harder to version-control than application code, vendor-specific.

**Q74. Trigger?**
Code that runs automatically in response to a DB event (`BEFORE INSERT`, `AFTER UPDATE`, etc.):
```sql
CREATE TRIGGER audit_update
AFTER UPDATE ON customers
FOR EACH ROW EXECUTE FUNCTION log_change();
```

Use sparingly — triggers are easy to misuse and hard to debug. Most "I need a trigger" cases are better solved at the application layer.

---

## 14. Performance tuning and explain plans

**Q75. EXPLAIN — what does it show?**
The query execution plan: which indexes (if any) are used, the join order, the estimated rows, and the cost. `EXPLAIN ANALYZE` (Postgres) actually runs the query and shows actual times.

```sql
EXPLAIN ANALYZE
SELECT * FROM orders WHERE customer_id = 42;

-- Index Scan using idx_orders_customer on orders  (cost=0.29..8.31 rows=2 width=...)  (actual time=0.012..0.014 rows=2 loops=1)
--   Index Cond: (customer_id = 42)
```

**Q76. Common bad signs in a plan?**
- `Seq Scan` on a large table with a selective `WHERE` — missing index.
- `Hash Join` with billions of rows on the build side — wrong join order.
- High actual rows vs estimated — stale stats.
- Repeated index lookups in a nested loop — N+1-style query.

**Q77. How do you find slow queries in production?**
- DB-side: `pg_stat_statements` (Postgres), slow query log (MySQL), DMVs (SQL Server).
- App-side: APM (DataDog, New Relic) traces with DB-span info.
- Logs: `spring.jpa.show-sql=true` for development; never in prod.

**Q78. Tips to speed up a slow query?**
1. Check the index — does it exist and is it being used?
2. Reduce returned columns and rows (`SELECT specific_cols`, `LIMIT`, paging).
3. Replace correlated subqueries with joins or CTEs.
4. Cache hot reads at the app layer.
5. Materialized views for expensive aggregates.
6. Partition large tables (range/list partitioning) so queries hit a subset.

**Q79. Read replicas?**
A copy of the primary that serves only reads — offloads scaling. Replication lag means reads can be slightly stale; route writes and "must-be-fresh" reads to the primary.

**Q80. Sharding / partitioning?**
- **Partitioning** — splitting one table into parts within the same DB by key (date, region) — transparent to queries. Reduces index size and scan cost.
- **Sharding** — splitting data across multiple DB instances. Hard: cross-shard queries, rebalancing, transactional integrity.

---

## 15. JDBC basics

**Q81. What is JDBC?**
Java Database Connectivity — the standard Java API for executing SQL and reading results.

**Q82. JDBC core types?**
- `DriverManager` / `DataSource` — get a `Connection`.
- `Connection` — represents a session with the DB; handles transactions.
- `Statement` — execute static SQL; vulnerable to SQL injection.
- `PreparedStatement` — parameterized; safe and reusable.
- `CallableStatement` — call stored procedures.
- `ResultSet` — iterate rows of a SELECT.

**Q83. Why prefer `PreparedStatement` over `Statement`?**
- **Security** — parameter binding prevents SQL injection.
- **Performance** — the DB caches the parsed plan and reuses it across executions.
- **Type safety** — bind via typed setters (`setLong`, `setString`).

**Q84. Try-with-resources for JDBC?**
```java
try (Connection c = ds.getConnection();
     PreparedStatement ps = c.prepareStatement("SELECT name FROM customers WHERE id = ?")) {
    ps.setLong(1, id);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getString("name");
    }
}
```

Auto-closes everything in reverse order even on exception.

**Q85. Batch updates?**
```java
ps.setLong(1, id1); ps.addBatch();
ps.setLong(1, id2); ps.addBatch();
int[] counts = ps.executeBatch();
```

Far faster than executing each statement individually — fewer round-trips.

---

## 16. Connection pooling

**Q86. Why pool connections?**
Opening a TCP connection and authenticating with the DB is expensive (10–100ms). A pool keeps a set of open connections, hands one to each request, and reclaims it after.

**Q87. Pool implementations?**
- **HikariCP** — fast, small, default in Spring Boot.
- **Apache Commons DBCP** — older, still common.
- **Tomcat JDBC Pool** — bundled with Tomcat.
- **C3P0** — legacy.

**Q88. Common pool settings?**
- `maximumPoolSize` — upper limit. Must be ≤ DB's max connections divided by app instances.
- `minimumIdle` — keep this many always ready.
- `connectionTimeout` — max wait when no connection is available.
- `idleTimeout` — close idle conns after this.
- `maxLifetime` — recycle every N minutes (avoids stale conns from infra timeouts).
- `leakDetectionThreshold` — log when a conn isn't returned in N ms (great for finding leaks).

**Q89. How do you size a pool?**
A common formula: `connections = ((core_count * 2) + effective_spindle_count)`. In practice, start small (10–20) and tune based on monitoring (active vs waiting connections, query times). **More is not always better** — too many concurrent connections can starve the DB.

**Q90. What's a connection leak?**
Code that gets a connection but doesn't return it (no `close()`). The pool starves; new requests block. Try-with-resources eliminates this in modern code; HikariCP's leak detection helps catch legacy bugs.

---

## 17. JPA and Hibernate

**Q91. JPA vs Hibernate?**
- **JPA** is a Java specification (`jakarta.persistence`) — interfaces, annotations, query language.
- **Hibernate** is the most popular **implementation** of JPA. Other implementations: EclipseLink, OpenJPA.

**Q92. `EntityManager` — what is it?**
JPA's session — your handle on the persistence context. Get one via `@PersistenceContext` (Spring/Java EE) or `EntityManagerFactory.createEntityManager()`.

**Q93. Persistence context?**
A first-level cache that holds **managed** entities for a transaction. Hibernate detects changes via dirty-checking at flush time and writes them to the DB.

**Q94. Entity states?**
- **New / transient** — `new` instance, no id, not associated with EM.
- **Managed / persistent** — known to the EM, changes auto-flushed.
- **Detached** — was managed, EM closed (or `evict`-ed). Changes won't be persisted unless re-attached via `merge()`.
- **Removed** — marked for delete; will be deleted at flush.

**Q95. `persist` vs `save` vs `merge`?**
- `persist` — JPA, makes a new entity managed. No-op if already managed; throws if id is set.
- `save` — Spring Data; calls persist for new, merge for existing.
- `merge` — copies the state of a detached entity into a managed one and returns the managed reference.

Always reassign the result: `customer = repo.save(customer);`.

**Q96. Cascade types?**
Operations that propagate from parent to children:
- `PERSIST`, `MERGE`, `REMOVE`, `REFRESH`, `DETACH`, or `ALL`.
- `orphanRemoval = true` deletes children removed from a collection.

**Q97. Fetch types — eager vs lazy?**
- **EAGER** — loaded with the parent in the same query (default for `@ManyToOne`, `@OneToOne`).
- **LAZY** — loaded on first access (default for `@OneToMany`, `@ManyToMany`).

**Almost always set `@ManyToOne` to LAZY** — eager fetch is a frequent N+1 / over-fetch source.

**Q98. The N+1 problem?**
Loading N parent entities triggers N more queries to fetch each parent's children (or referenced parent). Fix:
- `JOIN FETCH` in JPQL.
- `@EntityGraph(attributePaths = "children")` on the repo method.
- `hibernate.default_batch_fetch_size` to batch lazy loads.

**Q99. JPQL vs native SQL vs Criteria API?**
- **JPQL** — object-oriented query language; uses entity names. Default for `@Query`.
- **Native SQL** — actual DB SQL. Use `@Query(value = "...", nativeQuery = true)`.
- **Criteria API** — programmatic, type-safe queries. Verbose but useful for dynamic queries.

**Q100. `@Version` — what does it do?**
Marks a field for optimistic locking. Hibernate increments it on every UPDATE and adds `WHERE version = ?` — if 0 rows updated, throws `OptimisticLockException`.

**Q101. First-level vs second-level cache?**
- **L1** — the persistence context. Per `EntityManager`. Always on.
- **L2** — process-wide cache shared across EMs. Off by default; configure with Ehcache, Hazelcast, Infinispan. Useful for read-mostly entities.

**Q102. `flush` vs `commit`?**
- **flush** — sends pending SQL to the DB but the transaction is still open; changes are visible to your transaction but not to others until commit.
- **commit** — finalizes the transaction; all changes durable and visible.

**Q103. `LazyInitializationException` — when?**
You touched a lazy association after the persistence context closed (transaction ended). Fixes:
- Fetch what you need inside the service (`JOIN FETCH`, `@EntityGraph`).
- Map to DTOs **before** returning from the service.
- Avoid the anti-pattern of "Open Session in View" leaking the EM into the controller.

---

## 18. Spring Data JPA repository concerns

**Q104. Repository hierarchy?**
`Repository → CrudRepository → PagingAndSortingRepository → JpaRepository`.

**Q105. Method-name query derivation?**
Spring parses the method name into a JPQL query:
```java
List<Transaction> findByCustomerIdAndDateBetween(Long id, LocalDate from, LocalDate to);
Optional<Customer> findFirstByEmailIgnoreCase(String email);
List<Order> findByStatusOrderByCreatedAtDesc(String status);
```

Keywords: `And`, `Or`, `Between`, `LessThan`, `GreaterThan`, `Like`, `IgnoreCase`, `OrderBy`, `Top`, `First`.

**Q106. `@Query`?**
JPQL or native:
```java
@Query("SELECT t FROM Transaction t JOIN FETCH t.customer WHERE t.amount > :min")
List<Transaction> bigTransactions(@Param("min") BigDecimal min);

@Query(value = "SELECT * FROM transactions WHERE amount > ?1", nativeQuery = true)
List<Transaction> bigTransactionsNative(BigDecimal min);
```

**Q107. `@Modifying`?**
Mark a query as DML (UPDATE/DELETE). Required for non-SELECT queries. Usually combined with `@Transactional`.

```java
@Modifying
@Transactional
@Query("DELETE FROM Transaction t WHERE t.customer.id = :id")
int deleteByCustomerId(@Param("id") Long id);
```

**Q108. Pagination?**
```java
Page<Customer> findAll(Pageable p);
PageRequest.of(0, 20, Sort.by("name").ascending());
```

`Page` includes content + metadata (total, pages, current). Use `Slice` if you don't need the total count (cheaper).

**Q109. Projections?**
Return a subset of columns, mapped to a DTO or interface:
```java
interface NameOnly { String getName(); }

List<NameOnly> findByCity(String city);
```

Skipping columns reduces memory and avoids N+1 lazy loads.

**Q110. `EntityGraph`?**
Declarative way to specify which associations to fetch:
```java
@EntityGraph(attributePaths = {"orders", "address"})
List<Customer> findAll();
```

Equivalent to `JOIN FETCH` but reusable across queries.

---

## 19. Schema migrations

**Q111. Why use a migration tool (Flyway / Liquibase)?**
- Versioned, repeatable schema evolution.
- Same DDL runs in dev, staging, prod.
- Tracked in source control.
- Auto-applied on app startup or via CI.

**Q112. Flyway in practice?**
SQL files under `src/main/resources/db/migration` named `V<version>__<desc>.sql`:
```
V1__create_customers_table.sql
V2__add_email_index.sql
V3__rename_phone_to_phone_number.sql
```

Flyway runs them in order, records applied versions in `flyway_schema_history`, never re-runs an applied version.

**Q113. Liquibase vs Flyway?**
- **Flyway** — SQL-first, versioned files, simpler.
- **Liquibase** — declarative changesets in XML/YAML/JSON/SQL, supports rollback, more enterprise features.

For a Spring Boot service, Flyway is the lighter and more common choice.

**Q114. `ddl-auto` for production — what to set?**
`validate` — Hibernate verifies that the DB schema matches the entities at startup, fails fast if not. **Never** `update` or `create-drop` in prod.

---

## 20. SQL vs NoSQL

**Q115. SQL vs NoSQL — when?**
- **SQL** — strong schema, ACID transactions, complex relational queries, JOINs. Default choice for most business apps.
- **NoSQL** — relaxed schema, horizontal scale by design, specialized data shapes.

NoSQL families:
- **Document** (MongoDB, Couchbase) — JSON-like documents.
- **Key-Value** (Redis, DynamoDB) — fast lookups by key.
- **Wide-column** (Cassandra, HBase) — high write throughput, time-series.
- **Graph** (Neo4j) — relationships are first-class.

**Q116. CAP theorem?**
A distributed system can guarantee at most two of:
- **Consistency** — all nodes see the same data simultaneously.
- **Availability** — every request gets a response.
- **Partition tolerance** — system continues despite network splits.

In practice, network partitions happen, so it's really CP vs AP. RDBMS replicas often choose CP; many NoSQL systems (Cassandra, DynamoDB) choose AP.

**Q117. ACID vs BASE?**
- **ACID** (RDBMS) — strict consistency.
- **BASE** (NoSQL) — Basically Available, Soft state, Eventually consistent.

Eventual consistency means writes propagate over time; readers may see stale data briefly.

---

## 21. Database design — common interview prompts

**Q118. Design a schema for a retailer rewards program (this project).**
- `customers (id PK, name, email UNIQUE, created_at)`
- `transactions (id PK, customer_id FK, amount NUMERIC(10,2), date DATE, created_at, INDEX(customer_id, date))`

Optionally:
- `monthly_rewards_cache (customer_id, year_month, points, PRIMARY KEY (customer_id, year_month))` if monthly aggregates are hot.

**Q119. Design a many-to-many relationship.**
A join table.

`students (id, name)`
`courses (id, name)`
`enrollments (student_id FK, course_id FK, PRIMARY KEY(student_id, course_id), enrolled_at)`

The composite PK enforces "one enrollment per (student, course)."

**Q120. Design schema for an e-commerce order.**
- `customers`
- `products (id, name, price, stock_qty)`
- `orders (id, customer_id, status, total, created_at)`
- `order_items (id, order_id, product_id, quantity, price_at_purchase)`

Note `price_at_purchase` — preserve the historical price; product price may change later.

**Q121. Design schema for a hierarchical structure (e.g., employee/manager).**
Self-referencing FK:
```sql
employees (id PK, name, manager_id FK -> employees(id))
```

Recursive CTE walks the tree.

**Q122. How do you store a tree (categories with sub-categories)?**
Three classic approaches:
1. **Adjacency list** — `parent_id` column. Simple, slow for deep traversals.
2. **Path enumeration** — store the full path `"/electronics/phones/android"`. Easy to query a subtree.
3. **Nested set / closure table** — fast subtree queries, complex inserts.

Most apps use adjacency list + recursive CTE; switch to closure table if subtree queries dominate.

---

## 22. Common gotchas

**Q123. Why does `WHERE x = NULL` return no rows?**
Because in SQL, `NULL = anything` is **UNKNOWN**, not true. Use `WHERE x IS NULL`.

**Q124. Why do my datetimes shift by hours?**
Time zone confusion. Store timestamps in UTC (`TIMESTAMP WITH TIME ZONE` in Postgres, `TIMESTAMP` interpreted as UTC by your driver in MySQL). Convert in the application layer.

**Q125. `BIGINT` vs `INT` for IDs?**
Use `BIGINT` for anything that might grow past 2.1 billion (~`INT` max). Cheap insurance.

**Q126. UUID vs auto-increment ID — which?**
- **Sequential IDs** — small, simple, hot-spot on inserts (every insert hits the same B-tree page), but predictable and fast.
- **UUIDs** — global uniqueness, no coordination across services, larger (16 bytes), randomly inserted (worse cache locality). Use **UUIDv7** (time-ordered) to get the best of both.

**Q127. Why might `COUNT(*)` be slow on a big table?**
On Postgres without an index-only scan, `COUNT(*)` does a full table scan. MySQL InnoDB also scans (no shortcut for transactional tables). For approximate counts, use the planner's row estimate; for exact counts, maintain a counter or use a covering index.

**Q128. What's the gotcha with `DELETE` on a large table?**
- Bloats the WAL.
- Locks rows for the transaction's life.
- Doesn't return space to the OS until VACUUM (Postgres).

For very large deletes, batch (`DELETE … LIMIT 1000` in a loop) and avoid one giant transaction.

**Q129. Why might `INSERT` be slow despite indexes?**
Each insert must update every index. Heavy indexing slows writes. Strip unused indexes; consider deferring index creation until after a bulk load.

**Q130. What's "N+1 query" in REST/JPA terms?**
You return a list of N parents, and for each you trigger a separate query to load their children → N+1 SQL calls. Fix in JPA with `JOIN FETCH` or `@EntityGraph`. Confirm with SQL logging or APM.

**Q131. SELECT * — is it bad?**
In production code, yes:
- Sends more data than you need.
- Breaks if a column is added/removed.
- Skips covering indexes (the index doesn't have all columns).

Always select specific columns.

**Q132. Storing money in DOUBLE — what's wrong?**
Floating-point can't represent all decimals exactly (`0.1 + 0.2 ≠ 0.3`). Use `NUMERIC(precision, scale)` / `DECIMAL` in the DB and `BigDecimal` in Java.

---

## How to use this list

1. **Skim sections 1–8** first — these are the fundamentals every interviewer probes.
2. **Drill sections 10–12** (transactions, isolation, locking) — these are favorite "do they actually understand?" probes.
3. **Sections 17–18** are most relevant to the rewards project (you can point at concrete code).
4. The **gotchas in section 22** are great for showing depth — sprinkle one in when an answer seems too clean.

You should be able to answer any of these in 30 seconds or less. If a question takes longer, that's the topic to drill before tomorrow.
