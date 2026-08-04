# 03 — Spring Data — JPA & MongoDB: Concepts

## What This Topic Covers
- What ORM is and why JPA exists
- Hibernate as JPA's default implementation
- Entity lifecycle (managed, detached, persistent, removed)
- Fetching strategies (eager vs lazy) and the N+1 problem
- Spring Data JPA repositories
- MongoDB and document modeling
- Spring Data MongoDB and MongoTemplate

Read time: ~45 min.

---

## 1. ORM in 60 Seconds

**Object-Relational Mapping** bridges the gap between two different data models:
- **OOP**: classes, instances, references, inheritance
- **Relational DB**: tables, rows, columns, foreign keys

ORMs let you work with Java objects and they handle SQL underneath.

```java
// You write this
Customer c = customerRepository.findById(42).orElseThrow();
c.setName("Alice");
customerRepository.save(c);

// ORM translates to
// SELECT * FROM customers WHERE id = 42;
// UPDATE customers SET name = 'Alice' WHERE id = 42;
```

**JPA (Jakarta Persistence API)** is a standard — interfaces and annotations. **Hibernate** is the most popular implementation. Spring Data JPA wraps Hibernate to remove repository boilerplate.

```
Your code → Spring Data JPA → JPA (standard) → Hibernate (impl) → JDBC → DB
```

---

## 2. Defining an Entity

```java
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private CustomerStatus status;

    @Column(name = "created_at")
    private Instant createdAt;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    // getters, setters, equals based on id, etc.
}
```

### Key annotations

| Annotation | Purpose |
|---|---|
| `@Entity` | Marks the class as a JPA entity |
| `@Table` | DB table name (defaults to class name) |
| `@Id` | Primary key |
| `@GeneratedValue` | Auto-generated PK strategy: IDENTITY (DB autoincrement), SEQUENCE (DB sequence), AUTO (let JPA pick), TABLE (rare) |
| `@Column` | Maps a field to a column; tweaks nullable, length, unique |
| `@Enumerated(EnumType.STRING)` | Save enum as string. **Always prefer STRING over ORDINAL** — ORDINAL breaks if you reorder enum values |
| `@OneToMany`, `@ManyToOne`, `@OneToOne`, `@ManyToMany` | Relationships |
| `@Transient` | NOT persisted (computed field) |

### Relationships and the "owning side"

In `@OneToMany`, one side **owns** the relationship — the side with the foreign key column. The non-owning side uses `mappedBy`:

```java
@Entity
public class Customer {
    @OneToMany(mappedBy = "customer")     // non-owning, just a view
    private List<Order> orders;
}

@Entity
public class Order {
    @ManyToOne                            // owning side; FK column is here
    @JoinColumn(name = "customer_id")
    private Customer customer;
}
```

Modifications to relationships (adding/removing) only persist if you update the **owning side**. This trips up beginners constantly.

---

## 3. Entity Lifecycle (4 States)

```
       new()            persist() / save()
      ┌──────────┐    ┌─────────────────┐
      │ Transient├───►│    Managed      │
      └──────────┘    │  (Persistent)   │
                      └────┬───────┬────┘
                  remove() │       │ detach() / context closed
                           ▼       ▼
                      ┌────────┐ ┌───────────┐
                      │Removed │ │ Detached  │
                      └────────┘ └────┬──────┘
                                      │ merge()
                                      ▼
                                  Managed
```

| State | Meaning |
|---|---|
| **Transient** | New object (`new Customer()`). Not associated with persistence context. No DB representation. |
| **Managed** (Persistent) | In the persistence context. Changes auto-tracked and flushed at commit. |
| **Detached** | Was managed; persistence context closed (transaction ended) or `entityManager.detach()` called. Changes NOT tracked. To save changes, call `merge()`. |
| **Removed** | Marked for deletion via `entityManager.remove()`. Will be deleted at next flush. |

### The persistence context (a.k.a. first-level cache)

Each transaction has its own `EntityManager` and its own persistence context — a Map<Id, Entity> that holds managed entities. Two `findById(42)` calls in the same transaction return the **same instance** without a second SQL query. **Per-transaction caching** for free.

When the transaction commits, Hibernate **flushes** dirty entities — finds anything modified in the persistence context and writes UPDATEs to DB.

---

## 4. Fetching Strategies — EAGER vs LAZY

When you load a `Customer`, do you also load all its `Orders`?

**EAGER**: load related entity immediately. Issues a JOIN or extra query.
**LAZY**: don't load yet. Generate a proxy. Load only when accessed.

```java
@OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)   // ← LAZY (good)
private List<Order> orders;

@ManyToOne(fetch = FetchType.EAGER)    // ← default for @ManyToOne, but consider LAZY
private Customer customer;
```

### Defaults
| Relationship | JPA default | Best practice |
|---|---|---|
| `@OneToMany` | LAZY | LAZY |
| `@ManyToMany` | LAZY | LAZY |
| `@ManyToOne` | EAGER | **Make it LAZY** explicitly |
| `@OneToOne` | EAGER | LAZY |

**Rule:** Always default to LAZY. Eager fetching hides expensive queries and causes N+1 cascades.

### The LazyInitializationException trap

If you access a lazy collection AFTER the transaction is closed:

```java
public CustomerDto getCustomer(Long id) {
    Customer c = repo.findById(id).orElseThrow();    // tx active here
    return new CustomerDto(c.getName(), c.getOrders().size());   // tx closed here → BOOM
}                                                                // LazyInitializationException
```

Fix: do the work INSIDE the transaction, OR use `JOIN FETCH` to load eagerly when needed.

---

## 5. The N+1 Query Problem

The biggest performance pitfall in JPA. You write one query, you get N+1.

```java
List<Customer> customers = repo.findAll();           // 1 query (loads N customers)
for (Customer c : customers) {
    int orderCount = c.getOrders().size();           // N queries (one per customer to load orders)
}
```

If `findAll()` returns 1000 customers, you've made 1001 SQL queries. Catastrophic at scale.

### Three fixes

**Fix 1 — `JOIN FETCH` in JPQL** (most explicit)
```java
@Query("SELECT c FROM Customer c LEFT JOIN FETCH c.orders")
List<Customer> findAllWithOrders();
```

**Fix 2 — `@EntityGraph` on the repository method** (declarative)
```java
@EntityGraph(attributePaths = {"orders"})
List<Customer> findAll();
```

**Fix 3 — `@BatchSize` on the relationship** (lazy but batched)
```java
@OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
@BatchSize(size = 50)         // load 50 customers' orders in one query instead of one each
private List<Order> orders;
```

### Detection

Enable Hibernate SQL logging in dev:
```yaml
spring:
  jpa:
    properties:
      hibernate:
        show_sql: true
        format_sql: true
```

Watch the log for repeated similar queries. Or use `p6spy` to count queries per request. Or rely on Dynatrace's PurePath traces.

---

## 6. Spring Data JPA Repositories

Spring Data JPA generates implementations of repository interfaces at runtime — no boilerplate.

```java
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Method-name query derivation — Spring parses the name into a query
    Optional<Customer> findByEmail(String email);
    List<Customer> findByStatusAndCreatedAtAfter(CustomerStatus status, Instant since);
    long countByStatus(CustomerStatus status);

    // JPQL query
    @Query("SELECT c FROM Customer c WHERE c.email = :email AND c.status = 'ACTIVE'")
    Optional<Customer> findActiveCustomerByEmail(@Param("email") String email);

    // Native SQL
    @Query(value = "SELECT * FROM customers WHERE created_at > NOW() - INTERVAL '30 days'", nativeQuery = true)
    List<Customer> findRecent();

    // Modifying query
    @Modifying
    @Query("UPDATE Customer c SET c.status = 'ARCHIVED' WHERE c.lastSeenAt < :cutoff")
    int archiveStaleAccounts(@Param("cutoff") Instant cutoff);
}
```

### What `JpaRepository` gives you for free

| Method | What it does |
|---|---|
| `save(entity)` | Insert or update |
| `findById(id)` | Returns `Optional<T>` |
| `findAll()` | All rows (use carefully on large tables) |
| `findAll(Pageable)` | Paginated |
| `count()` | SELECT COUNT(*) |
| `deleteById(id)` | DELETE WHERE id = ? |
| `existsById(id)` | SELECT 1 ... LIMIT 1 |

### Pageable and Sort

```java
public Page<Customer> list(Pageable pageable) {
    return customerRepository.findAll(pageable);
}

// Caller passes:
Pageable p = PageRequest.of(0, 20, Sort.by("createdAt").descending());
```

`Page<T>` includes content + total count + has-more flags. Works seamlessly with REST pagination response.

---

## 7. Specifications and Criteria — Dynamic Queries

When you have many optional filters:

```java
public List<Customer> search(SearchCriteria c) {
    Specification<Customer> spec = Specification.where(null);
    if (c.status() != null) {
        spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), c.status()));
    }
    if (c.email() != null) {
        spec = spec.and((root, q, cb) -> cb.like(root.get("email"), "%" + c.email() + "%"));
    }
    return customerRepository.findAll(spec);
}
```

Type-safe, composable. Avoids string-concat SQL injection. Use when query shape is dynamic.

---

## 8. MongoDB — A Different Model

Mongo is **document-oriented** (JSON-like), not relational. Different mental model:

| Concept | Relational (Postgres) | Mongo |
|---|---|---|
| Storage unit | Row | Document (JSON-ish BSON) |
| Group | Table | Collection |
| Schema | Strict | Flexible (per-document) |
| Joins | Native | Limited (`$lookup`); often denormalize |
| Transactions | Native | Multi-doc since 4.0; expensive |
| Best for | Highly relational data, strong consistency | Hierarchical / flexible / write-heavy data |

### When to pick Mongo over Postgres
- Schema varies per document (different optional fields per customer)
- Hierarchical or nested data (customer profile with embedded preferences, addresses, recent activity)
- You don't need cross-collection ACID transactions
- High write throughput

You used Mongo at Evernorth for **customer data, support tickets, interaction logs** — all good Mongo fits because each ticket has different fields based on issue type.

---

## 9. Document Modeling — Embed vs Reference

```js
// Embedded
{
  _id: "customer-42",
  name: "Alice",
  email: "alice@x.com",
  preferences: { lang: "en", theme: "dark", timezone: "America/Chicago" },
  recentTickets: [
    { id: "T-1", subject: "Login issue", status: "open" },
    { id: "T-2", subject: "Billing question", status: "closed" }
  ]
}

// Referenced (separate collection)
{
  _id: "customer-42",
  name: "Alice",
  ticketIds: ["T-1", "T-2"]
}
```

### Decision rule
- **Embed** if accessed together, bounded size, tight coupling. Read once, get everything.
- **Reference** if independently queried, unbounded growth (millions of tickets per customer = bad embed), or shared across documents.

### Anti-patterns
- Unbounded embedded arrays: pushing forever to one document until it hits Mongo's 16MB limit
- Deeply nested structures: aggregations get gnarly
- Naive referential integrity expectations: Mongo doesn't enforce FK relationships

---

## 10. Spring Data MongoDB

```java
@Document(collection = "customers")
public class Customer {
    @Id
    private String id;

    private String name;
    private String email;

    @Indexed
    private CustomerStatus status;

    @CreatedDate
    private Instant createdAt;

    private List<TicketSummary> recentTickets;
}

public interface CustomerRepository extends MongoRepository<Customer, String> {
    Optional<Customer> findByEmail(String email);
    List<Customer> findByStatus(CustomerStatus status);
    List<Customer> findByCreatedAtAfter(Instant cutoff);
}
```

Repository derivation works the same way as JPA. Spring Data MongoDB also gives you:

### MongoTemplate — for complex queries

```java
@Service
@RequiredArgsConstructor
public class TicketAggregationService {

    private final MongoTemplate mongoTemplate;

    public List<TicketCount> countByStatus(String customerId) {
        Aggregation agg = Aggregation.newAggregation(
            Aggregation.match(Criteria.where("customerId").is(customerId)),
            Aggregation.group("status").count().as("count"),
            Aggregation.project("count").and("status").previousOperation()
        );
        return mongoTemplate.aggregate(agg, "tickets", TicketCount.class).getMappedResults();
    }
}
```

You used MongoTemplate at Evernorth for "complex aggregation queries and custom repository implementations" — be ready to talk about a specific aggregation you wrote.

---

## 11. Indexing in Mongo

Mongo indexes work like Postgres B-tree indexes — you index fields you query/filter/sort on.

```java
@Document(collection = "tickets")
public class Ticket {
    @Id
    private String id;

    @Indexed                                          // single-field index
    private String customerId;

    @Indexed
    private TicketStatus status;

    @CompoundIndex(name = "customer_status",         // composite index
                   def = "{'customerId': 1, 'status': 1}")
    private Instant createdAt;
}
```

### Compound index leftmost-prefix rule
Index `{customerId: 1, status: 1}` helps:
- `find({customerId: ...})`
- `find({customerId: ..., status: ...})`

Does NOT help:
- `find({status: ...})` alone — `status` isn't the leftmost column

### TTL indexes (Mongo-specific)
Auto-expire documents:
```java
@Indexed(expireAfterSeconds = 3600)
private Instant createdAt;
```
Mongo deletes documents 1 hour after createdAt. Good for session data, audit logs.

---

## 12. Spring Data Repositories vs MongoTemplate — When to Use Which

**Repository pattern** (`MongoRepository`):
- Simple CRUD
- Method-name query derivation
- Pageable support
- Default for 80% of cases

**MongoTemplate**:
- Complex aggregation pipelines
- Dynamic queries (build on the fly)
- Bulk operations
- Custom logic that doesn't fit the repo abstraction

You typically inject BOTH and use whichever fits the operation.

---

## 13. Transactions in Mongo

Mongo is single-document atomic by default — operations on one document are atomic. **Multi-document transactions** were added in 4.0 (replica sets) and 4.2 (sharded clusters), but they're expensive and are usually a sign you should redesign for embedded structures.

In Spring:
```java
@Transactional
public void linkTicketToCustomer(String ticketId, String customerId) {
    // Wraps in a Mongo transaction (requires replica set / sharded cluster)
    customerRepository.addTicketReference(customerId, ticketId);
    ticketRepository.linkToCustomer(ticketId, customerId);
}
```

In practice, you usually don't need this in Mongo apps — you embed related data in one document and avoid the multi-doc problem entirely.

---

## 14. Tying Back to Your Daily Work at Evernorth

You wrote: "Spring Data MongoDB using MongoTemplate for complex aggregation queries and custom repository implementations."

A panelist will probe:
- "Why Mongo and not Postgres for the support portal?" → Flexible schema for tickets (each ticket has different fields by issue type), hierarchical customer data with embedded preferences and recent interactions, write-heavy ticket creation.
- "Walk me through a complex aggregation you wrote." → Be ready with a real example.
- "How did you avoid N+1 queries in JPA on the migration project?" → JOIN FETCH and @EntityGraph.

---

## 15. Test Your Understanding

1. What are the 4 entity states?
2. Why default to LAZY fetching?
3. What's the N+1 problem and three ways to fix it?
4. What's the difference between `JpaRepository` and `MongoTemplate` ergonomically?
5. When would you embed vs reference in Mongo?
6. What's the persistence context / first-level cache?
7. What does `mappedBy` mean and which side is "owning"?
8. Why is `@Enumerated(EnumType.STRING)` better than `EnumType.ORDINAL`?

If you can articulate these → you're ready for the Q&A.

---

## Next

Move to `04-spring-service-transactions/01-concepts.md`.
