package com.learn.javacore;

import java.util.*;

/*
 * EXERCISE 9.2 — Collections side-by-side
 * =====================================================================
 *
 * GOAL
 *   See the behavioral difference between four collections:
 *     - ArrayList    → indexed, fast iteration, ordered by insertion
 *     - LinkedList   → fast inserts at ends, slow random access
 *     - HashSet      → no duplicates, no order
 *     - TreeSet      → no duplicates, sorted
 *     - LinkedHashSet→ no duplicates, INSERTION order preserved
 *
 * WHAT TO TYPE in main():
 *
 *   List<String> arr = new ArrayList<>(List.of("b", "a", "c", "a"));
 *   System.out.println("ArrayList:    " + arr);
 *
 *   Set<String> hash = new HashSet<>(arr);
 *   System.out.println("HashSet:      " + hash);          // no order, no dupes
 *
 *   Set<String> tree = new TreeSet<>(arr);
 *   System.out.println("TreeSet:      " + tree);          // sorted, no dupes
 *
 *   Set<String> linked = new LinkedHashSet<>(arr);
 *   System.out.println("LinkedHashSet:" + linked);        // insertion order, no dupes
 *
 *   Map<String, Integer> tree2 = new TreeMap<>(Map.of("b",2,"a",1,"c",3));
 *   System.out.println("TreeMap:      " + tree2);          // sorted by key
 *
 * EXPECTED OUTPUT (HashSet order is unspecified — yours may vary)
 *   ArrayList:    [b, a, c, a]
 *   HashSet:      [a, b, c]
 *   TreeSet:      [a, b, c]
 *   LinkedHashSet:[b, a, c]
 *   TreeMap:      {a=1, b=2, c=3}
 *
 * INTERVIEW NOTE
 *   ConcurrentHashMap > Hashtable in modern Java. Hashtable is legacy
 *   (synchronized methods, slow under contention).
 * =====================================================================
 */
public class CollectionsDemo {
    public static void main(String[] args) {
        // TODO
    }
}
