package com.learn.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/*
 * EXERCISE 3 — Spring Data JPA repository
 * =====================================================================
 *
 * GOAL
 *   Add custom finder methods that demonstrate four techniques:
 *   method-name derivation, @Query JPQL, @EntityGraph, and pagination.
 *
 * STARTING POINT
 *   Already extends JpaRepository<Book, Long> so save(), findAll(),
 *   etc. work for the seeder. You're adding ON TOP of that.
 *
 * WHAT TO TYPE (add inside the interface body)
 *
 *   1. Method-name derivation:
 *
 *        List<Book> findByTitleContaining(String fragment);
 *        long       countByAuthorName(String name);
 *
 *      Spring Data parses these names into JPQL automatically.
 *      Misspelled property names fail at startup — fail-fast.
 *
 *   2. @Query JPQL with JOIN FETCH (avoids N+1 when accessing author):
 *
 *        @Query("SELECT b FROM Book b JOIN FETCH b.author ORDER BY b.year")
 *        List<Book> findAllWithAuthor();
 *
 *   3. @EntityGraph — same effect, different syntax. Reusable across
 *      methods, composes with derivation:
 *
 *        @EntityGraph(attributePaths = "author")
 *        List<Book> findByYearGreaterThan(int year);
 *
 *   Imports needed:
 *      import java.util.List;
 *      import org.springframework.data.jpa.repository.EntityGraph;
 *      import org.springframework.data.jpa.repository.Query;
 *
 * WHY EACH MATTERS
 *   - Method-name derivation: zero boilerplate for simple finders.
 *   - @Query: needed for joins, projections, anything beyond CRUD.
 *   - @EntityGraph: declarative fetch override; reuses the method-name
 *     query syntax. Often cleaner than JOIN FETCH for many methods.
 *   - JpaRepository's findAll(Pageable) gives pagination for free —
 *     used in JpaApp directly.
 *
 * BREAK IT
 *   - Misspell `findByTittleContaining` → startup error referring to
 *     property "tittle". Read the message — it tells you what's wrong.
 *   - Remove JOIN FETCH from #2 → access b.getAuthor().getName() in
 *     JpaApp triggers N+1 (one extra SELECT per unique author).
 *     Toggle spring.jpa.show-sql=true to count queries.
 * =====================================================================
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    // TODO: add the custom finder methods listed above.
}
