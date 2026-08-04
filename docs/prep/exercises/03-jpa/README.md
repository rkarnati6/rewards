# Topic 03 — Spring Data JPA: Hands-on

Single mini-app demonstrating four JPA repository techniques: method-name derivation, `@Query` JPQL, `@EntityGraph`, and pagination.

## Files

```
src/main/java/com/learn/jpa/
├── JpaApp.java                  (bootstrap — runs once and prints results)
├── Author.java                  (already complete — JPA entity)
├── Book.java                    (already complete — JPA entity, @ManyToOne Author)
├── DataSeeder.java              (already complete — seeds H2 with sample data)
└── BookRepository.java          ← TODO  (you write the repository methods)
```

## Concepts demonstrated

1. **Method-name derivation** — `findByTitleContaining`, `countByAuthorName`
2. **`@Query` JPQL** — for joins and projections
3. **`@EntityGraph`** — declarative fetching alternative to `JOIN FETCH`
4. **Pagination** — `Page<Book> findAll(Pageable)`

## Run

```bash
mvn -q exec:java -Dexec.mainClass="com.learn.jpa.JpaApp"
```

Expected output (after you fill in the repo):
```
[1] findByTitleContaining("Spring") -> 2 books
[2] countByAuthorName("Rod Johnson") -> 1
[3] @Query JPQL find all with author -> 4 books
[4] @EntityGraph fetch -> 4 books with author eagerly loaded
[5] Page 0/2 (size 2) -> 2 books, total 4 across 2 pages
```

## See also

- The rewards app's `TransactionRepository` already shows JOIN FETCH (we walked through it).
- Q&A pointers: cram-sheet question on N+1, scenario-based question 12.3.
