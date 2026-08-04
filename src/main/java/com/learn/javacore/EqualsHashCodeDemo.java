package com.learn.javacore;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/*
 * EXERCISE 9.1 — equals / hashCode contract
 * =====================================================================
 *
 * GOAL
 *   Show that overriding equals WITHOUT overriding hashCode breaks
 *   hash-based collections.
 *
 * WHAT TO TYPE
 *
 *   1. In Person, implement equals() ONLY (no hashCode):
 *
 *        @Override public boolean equals(Object o) {
 *            if (this == o) return true;
 *            if (!(o instanceof Person p)) return false;
 *            return id == p.id && Objects.equals(name, p.name);
 *        }
 *
 *      In main(), notice that adding the same Person twice to a HashSet
 *      results in TWO entries — broken contract.
 *
 *   2. Then add the matching hashCode():
 *
 *        @Override public int hashCode() {
 *            return Objects.hash(id, name);
 *        }
 *
 *      Re-run — set now correctly de-dupes to ONE entry.
 *
 * THE CONTRACT
 *   - If a.equals(b), then a.hashCode() == b.hashCode().
 *   - Hash-based collections use hashCode to bucket; equals to confirm.
 *   - Two equal objects in different buckets means HashSet/HashMap
 *     don't see them as duplicates → bugs.
 *
 * INTERVIEW NOTE
 *   Records auto-generate both correctly. Lombok's @EqualsAndHashCode
 *   generates them. Hand-rolling is rarely needed.
 *
 * EXPECTED OUTPUT (after both methods are implemented)
 *   set size: 1
 *   contains alice: true
 * =====================================================================
 */
public class EqualsHashCodeDemo {

    static class Person {
        final long id;
        final String name;
        Person(long id, String name) { this.id = id; this.name = name; }

        // TODO: override equals() and hashCode() per the comment block.
    }

    public static void main(String[] args) {
        Set<Person> set = new HashSet<>();
        set.add(new Person(1, "Alice"));
        set.add(new Person(1, "Alice"));        // same identity
        System.out.println("set size: " + set.size());                 // expected: 1
        System.out.println("contains alice: " + set.contains(new Person(1, "Alice")));  // expected: true
    }
}
