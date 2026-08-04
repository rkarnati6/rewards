package com.learn.modernjava.optionals;

import java.util.Map;
import java.util.Optional;

/*
 * EXERCISE 10.2 — Optional patterns
 * =====================================================================
 *
 * GOAL
 *   Practice the FOUR Optional methods that come up in interviews:
 *   isPresent / orElse / map / orElseThrow.
 *
 * WHAT TO TYPE inside main()
 *
 *   1. orElse — return a default if absent:
 *      String name1 = lookup("alice").orElse("UNKNOWN");
 *      System.out.println("Alice: " + name1);
 *      String name2 = lookup("zelda").orElse("UNKNOWN");
 *      System.out.println("Zelda: " + name2);
 *
 *   2. map — transform the value if present:
 *      Optional<Integer> nameLen = lookup("bob").map(String::length);
 *      System.out.println("Bob length: " + nameLen.orElse(-1));
 *
 *   3. orElseThrow — explicit exception when absent:
 *      try {
 *          String name = lookup("missing").orElseThrow(
 *              () -> new IllegalStateException("not found"));
 *      } catch (IllegalStateException e) {
 *          System.out.println("Caught: " + e.getMessage());
 *      }
 *
 *   4. ifPresent — side-effect if present:
 *      lookup("carol").ifPresent(n -> System.out.println("Found Carol: " + n));
 *      lookup("missing").ifPresent(n -> System.out.println("Should not print: " + n));
 *
 * THINGS TO AVOID (call out in interview)
 *   - DON'T use Optional as a method PARAMETER (use overloads or null+@Nullable).
 *   - DON'T use Optional as a FIELD type (use null with discipline).
 *   - DON'T return Optional<List<X>> — return an empty list instead.
 * =====================================================================
 */
public class OptionalDemo {

    static final Map<String, String> DB = Map.of(
            "alice", "Alice Johnson",
            "bob",   "Bob Smith",
            "carol", "Carol Davis"
    );

    static Optional<String> lookup(String key) {
        return Optional.ofNullable(DB.get(key));
    }

    public static void main(String[] args) {
        // TODO: type the four patterns from the comment block.
    }
}
