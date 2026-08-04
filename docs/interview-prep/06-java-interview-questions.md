# Java — Technical Interview Questions

A comprehensive bank of conceptual Java questions for a Java + Web API developer technical interview. **No coding problems** — pure technical Q&A organized by topic so you can drill the areas you're weakest in.

Each question has a short, interview-ready answer. Where useful, a follow-up "they might dig deeper into..." note.

---

## Sections

1. [OOP fundamentals](#1-oop-fundamentals)
2. [Classes, constructors, initialization](#2-classes-constructors-initialization)
3. [Inheritance, polymorphism, abstract vs interface](#3-inheritance-polymorphism-abstract-vs-interface)
4. [Access modifiers](#4-access-modifiers)
5. [Keywords: `static`, `final`, `volatile`, `transient`](#5-keywords-static-final-volatile-transient)
6. [Strings and the String pool](#6-strings-and-the-string-pool)
7. [`Object` class — `equals`, `hashCode`, `toString`, `clone`](#7-object-class--equals-hashcode-tostring-clone)
8. [Exception handling](#8-exception-handling)
9. [Generics](#9-generics)
10. [Collections framework](#10-collections-framework)
11. [Map internals — `HashMap`, `LinkedHashMap`, `TreeMap`, `ConcurrentHashMap`](#11-map-internals--hashmap-linkedhashmap-treemap-concurrenthashmap)
12. [Comparable vs Comparator, sorting](#12-comparable-vs-comparator-sorting)
13. [Wrappers, autoboxing, immutability](#13-wrappers-autoboxing-immutability)
14. [`java.time` (modern date/time API)](#14-javatime-modern-datetime-api)
15. [Multithreading and concurrency basics](#15-multithreading-and-concurrency-basics)
16. [Synchronization, locks, atomic classes](#16-synchronization-locks-atomic-classes)
17. [`ExecutorService`, `Future`, `CompletableFuture`](#17-executorservice-future-completablefuture)
18. [Virtual threads (Java 21)](#18-virtual-threads-java-21)
19. [JVM architecture and memory model](#19-jvm-architecture-and-memory-model)
20. [Garbage collection](#20-garbage-collection)
21. [Class loading and reflection](#21-class-loading-and-reflection)
22. [Java 8 features — lambdas, streams, `Optional`, default methods](#22-java-8-features--lambdas-streams-optional-default-methods)
23. [Modern Java features — records, sealed, pattern matching, text blocks, switch expressions](#23-modern-java-features--records-sealed-pattern-matching-text-blocks-switch-expressions)
24. [Design patterns](#24-design-patterns)
25. [SOLID principles](#25-solid-principles)
26. [Miscellaneous / common gotchas](#26-miscellaneous--common-gotchas)

---

## 1. OOP fundamentals

**Q1. What are the four pillars of OOP?**
- **Encapsulation** — bundle data and behavior together; expose a controlled interface.
- **Inheritance** — derive a class from another to reuse and extend behavior.
- **Polymorphism** — a single interface, multiple implementations (overriding) and methods with different argument lists (overloading).
- **Abstraction** — show only the essential interface; hide implementation details.

**Q2. Difference between class and object?**
A class is a blueprint; an object is an instance of that blueprint allocated in memory. The class defines fields and methods; the object holds actual values.

**Q3. Difference between method overloading and overriding?**
- **Overloading** — same method name, different parameter list, in the same class. Resolved at **compile time** (static binding).
- **Overriding** — same method signature in a subclass replacing the parent's implementation. Resolved at **runtime** (dynamic dispatch).

**Q4. Can you override a `static` method?**
No — `static` methods belong to the class, not the instance. You can declare a `static` method with the same signature in a subclass, but that's **method hiding**, not overriding. The call is resolved by the reference type, not the object type.

**Q5. Can you override a `private` method?**
No — `private` methods are not visible to subclasses, so there's nothing to override. You can declare a same-named method in the subclass, but it's a separate method.

**Q6. Can you override a `final` method?**
No — `final` explicitly forbids overriding. `final` on a class forbids subclassing entirely.

**Q7. What is dynamic dispatch / runtime polymorphism?**
When you call `parentRef.method()` on an object whose actual class is a subclass, the JVM dispatches to the subclass's overridden method based on the **runtime type**, not the compile-time reference type. This is the engine of polymorphism.

**Q8. What is encapsulation in practice?**
Make fields `private`, expose `public` getters/setters (or only the methods that make sense). Force callers to go through your interface so you can change internals later without breaking them.

---

## 2. Classes, constructors, initialization

**Q9. What is a constructor? Can it be private?**
A special method invoked at object creation. Same name as the class, no return type. Yes, it can be `private` — used in singletons or to force factory-method creation.

**Q10. Default constructor — when does Java provide one?**
If you write **no** constructors at all, the compiler inserts a no-arg public constructor. The moment you declare any constructor, the default disappears.

**Q11. `this()` and `super()` — what are they?**
- `this(...)` — call another constructor in the same class.
- `super(...)` — call a constructor of the parent class.
Both must be the **first statement** of the constructor; you can use only one (not both).

**Q12. Order of initialization?**
1. Static fields and static initializer blocks of the parent (only once, at class load).
2. Static fields and static initializer blocks of the child.
3. For each instance creation:
   a. Instance fields and instance initializer blocks of the parent.
   b. Parent constructor.
   c. Instance fields and instance initializer blocks of the child.
   d. Child constructor.

**Q13. Constructor chaining?**
A constructor calling another constructor (`this(...)` for the same class, `super(...)` for the parent). If you don't write `super(...)`, the compiler inserts `super()` for you — which fails if the parent has no no-arg constructor.

**Q14. What if a parent has only parameterized constructors and the child constructor doesn't call `super(...)`?**
Compile error. The child must call a valid parent constructor explicitly.

**Q15. Can a constructor be abstract?**
No. Abstract means "no implementation"; constructors must run to initialize an object.

**Q16. What is a copy constructor?**
A constructor that takes another instance of the same class and copies its fields. Java doesn't generate one automatically (unlike C++).

---

## 3. Inheritance, polymorphism, abstract vs interface

**Q17. Does Java support multiple inheritance?**
Not for classes (single inheritance). It does support multiple **interface** inheritance — a class can implement many interfaces.

**Q18. Why no multiple class inheritance?**
The "diamond problem" — if class C extends both A and B, and both define `foo()`, which wins? Java sidesteps this by allowing only single class inheritance plus multiple interface inheritance, and (since Java 8) requires you to explicitly resolve diamond conflicts on `default` methods.

**Q19. Abstract class vs interface — when to use which?**

| Concern | Abstract class | Interface |
|---|---|---|
| State (fields) | Yes — instance fields | Only `public static final` constants |
| Constructors | Yes | No |
| Method body | Methods with or without body | Methods abstract by default; `default` and `static` methods allowed (Java 8+) |
| Multiple inheritance | Single | Multiple |
| Access modifiers on methods | Any | `public` (implicit) |
| When to use | Shared base with state and partial implementation | Capability contract |

Rule of thumb: **start with an interface**. Move to an abstract class only when you need shared state or a partial implementation that subclasses extend.

**Q20. Can an interface have implementations now?**
Yes — `default` methods (since Java 8) provide a default implementation. `static` methods on interfaces are also allowed. Java 9 added `private` methods on interfaces (used to share code between default methods).

**Q21. Why were `default` methods added in Java 8?**
To extend interfaces (e.g., add `forEach` to `Collection`) without breaking every existing implementation. Default methods give the compiler something to fall back to.

**Q22. Can an interface extend another interface?**
Yes, and it can extend many: `interface Foo extends Bar, Baz`.

**Q23. Can an abstract class have a constructor?**
Yes. It runs when a concrete subclass is instantiated. You can't `new AbstractClass()` directly, but its constructor still runs as part of subclass initialization.

**Q24. What is method hiding?**
When a subclass declares a `static` method with the same signature as a parent's static method. The parent's method is hidden, not overridden. Resolution is by the reference type at compile time.

**Q25. What is upcasting and downcasting?**
- **Upcasting** — `Animal a = new Dog();` — implicit, always safe.
- **Downcasting** — `Dog d = (Dog) a;` — explicit, must be the actual type at runtime, else `ClassCastException`. Use `instanceof` first.

**Q26. What is the `instanceof` operator?**
Tests whether an object is an instance of a particular class or interface (or any subtype). Pattern-matching `instanceof` (Java 16+) lets you bind it to a variable: `if (o instanceof Dog d) d.bark();`.

---

## 4. Access modifiers

**Q27. What are the four access modifiers?**

| Modifier | Same class | Same package | Subclass (any package) | Anywhere |
|---|:-:|:-:|:-:|:-:|
| `private` | ✓ | | | |
| (default / package-private) | ✓ | ✓ | | |
| `protected` | ✓ | ✓ | ✓ | |
| `public` | ✓ | ✓ | ✓ | ✓ |

**Q28. What's the difference between `protected` and the default?**
`protected` adds visibility to subclasses outside the package; default doesn't.

**Q29. Can a top-level class be `private`?**
No. Top-level classes can be `public` or default (package-private). `private` and `protected` apply only to nested/inner classes and members.

---

## 5. Keywords: `static`, `final`, `volatile`, `transient`

**Q30. What does `static` mean?**
Belongs to the class, not the instance. Loaded once into the class's metadata. Can be applied to fields, methods, nested classes, and initializer blocks.

**Q31. Why is `main` static?**
The JVM calls `main` before any object exists. Without `static`, the JVM would have to instantiate the class first — chicken-and-egg.

**Q32. Can a `static` method access non-static members?**
Not directly — there's no `this`. It can access them through an explicit instance: `someInstance.field`.

**Q33. What does `final` mean on a variable, method, class?**
- **Variable** — reference can't be reassigned. (The object it points to may still be mutable!)
- **Method** — can't be overridden.
- **Class** — can't be subclassed (e.g., `String`, `Integer`).

**Q34. What's the difference between `final` and immutable?**
A `final` reference still points to the same object, but the object can change (`final List<X> list = new ArrayList<>(); list.add(...)` works). **Immutable** means the object's state can't change after construction. They're independent.

**Q35. What does `volatile` mean?**
Tells the JVM that a field may be written by multiple threads. Reads always come from main memory, writes go straight to main memory — no per-thread caching. Also establishes a **happens-before** edge: a write to a volatile is visible to subsequent reads. **Does not provide atomicity** for compound operations like `i++`.

**Q36. `volatile` vs `synchronized`?**
- `volatile` — visibility only, no atomicity. Cheaper.
- `synchronized` — both visibility and mutual exclusion, full atomic block.

Use `volatile` for simple flags (`boolean running`); `synchronized` (or atomic classes) for compound operations.

**Q37. What does `transient` mean?**
Tells Java's serialization mechanism to skip this field. Used for fields that shouldn't or can't be serialized (e.g., a thread reference, a derived value, a password).

---

## 6. Strings and the String pool

**Q38. Why is `String` immutable?**
Several reasons:
- **Thread safety** — shared without synchronization.
- **String pool** — interned strings can be reused safely.
- **Hashing** — `String`'s hashCode can be cached because it never changes; safe `HashMap` key.
- **Security** — APIs that take a String (e.g., file paths, class names) can't be mutated by another thread between check and use.

**Q39. What is the String pool?**
A region of the heap (since Java 7) where the JVM interns String literals. Multiple references to `"hello"` point to the same object. `new String("hello")` creates a *new* object outside the pool; call `.intern()` to put it in.

**Q40. `String s = "hello"` vs `String s = new String("hello")` — how many objects?**
- `"hello"` — one object in the pool (or reused).
- `new String("hello")` — one object in the pool **and** one on the heap. Two total.

**Q41. `String` vs `StringBuilder` vs `StringBuffer`?**
- `String` — immutable, thread-safe.
- `StringBuilder` — mutable, **not** thread-safe, fast.
- `StringBuffer` — mutable, thread-safe (synchronized methods), slower.

For single-threaded mutable string building, prefer `StringBuilder`.

**Q42. Why is concatenating Strings in a loop bad?**
Each `+` creates a new String. In a loop with N iterations, you do O(N²) total work. Use `StringBuilder` instead.
*(In modern Java, simple `a + b` outside a loop is compiled to `StringBuilder` automatically — but the loop case is still bad because the compiler creates a fresh builder each iteration.)*

**Q43. What does `String.intern()` do?**
Returns a canonical representation from the String pool. If the pool already has an equal string, returns it; otherwise adds the current string and returns it.

**Q44. `==` vs `.equals()` for Strings?**
`==` compares references (memory address). `.equals()` compares characters. For correct string comparison, **always** use `.equals()` — `==` only "works" because of pool interning, which isn't guaranteed for non-literal strings.

---

## 7. `Object` class — `equals`, `hashCode`, `toString`, `clone`

**Q45. What does `Object.equals` do by default?**
Reference equality — same as `==`. You override it to define logical equality (e.g., two `Customer` objects with the same id).

**Q46. The `equals`/`hashCode` contract?**
1. If `a.equals(b)`, then `a.hashCode() == b.hashCode()`.
2. If `a.hashCode() == b.hashCode()`, `a` and `b` are *not necessarily* equal (collisions allowed).
3. `equals` must be reflexive, symmetric, transitive, consistent.
4. `a.equals(null)` must return `false`.

Breaking the contract breaks hash-based collections (`HashMap`, `HashSet`).

**Q47. What happens if you override `equals` but not `hashCode`?**
Two "equal" objects can hash to different buckets. `HashMap.get` looks in the wrong bucket and returns null. Hash-based collections become unreliable.

**Q48. Can `equals` ever be true when `==` is false?**
Yes — different references, equal contents (e.g., two `String` objects with the same characters created via `new String`).

**Q49. What does `Object.toString()` return by default?**
`ClassName@hexHash` (e.g., `Customer@1f8d3c2`). Override for useful debugging output.

**Q50. What's the issue with `Object.clone()`?**
- It's a shallow copy by default (fields of reference type still point to the same objects).
- Requires implementing `Cloneable` (a marker interface, weird design).
- Throws checked `CloneNotSupportedException`.

Modern Java: prefer copy constructors, factory methods, or records (which are inherently easy to copy).

---

## 8. Exception handling

**Q51. Checked vs unchecked exceptions?**
- **Checked** — extend `Exception` (but not `RuntimeException`). Compiler forces you to catch or declare them. e.g., `IOException`, `SQLException`.
- **Unchecked** — extend `RuntimeException`. No compiler enforcement. e.g., `NullPointerException`, `IllegalArgumentException`.

**Q52. Why are checked exceptions controversial?**
They can force noisy `try/catch` boilerplate up the call stack and tightly couple methods to specific failure modes. Modern frameworks (Spring, Hibernate) wrap checked exceptions in unchecked equivalents (e.g., `DataAccessException`). For new APIs, prefer unchecked unless you have a strong recovery story for callers.

**Q53. `throw` vs `throws`?**
- `throw` — actually throws an exception: `throw new IllegalStateException("...")`.
- `throws` — method signature declaration: `void foo() throws IOException`.

**Q54. What's the order of `try / catch / finally`?**
1. `try` runs.
2. If an exception occurs, the matching `catch` runs.
3. `finally` runs always — exception or not, even if you `return` from `try` or `catch`.

**Q55. Does `finally` run if you `return` inside `try`?**
Yes. The return value is computed, then `finally` runs, then the value is returned. If `finally` itself contains a `return`, **it overrides** the original return — almost always a bug.

**Q56. Does `finally` run on `System.exit`?**
No — `System.exit` terminates the JVM immediately.

**Q57. What is try-with-resources?**
Auto-closes resources that implement `AutoCloseable`. Replaces the old `try { ... } finally { reader.close(); }` boilerplate:

```java
try (var reader = Files.newBufferedReader(path)) {
    return reader.readLine();
}   // reader closed automatically
```

If both the body and `close()` throw, the body's exception is the primary; `close()`'s is added as a *suppressed* exception.

**Q58. Multi-catch?**
Java 7+: catch multiple exception types in one block:

```java
catch (IOException | SQLException e) { ... }
```

The variable `e` is implicitly `final`.

**Q59. Custom exceptions — when?**
When the standard ones don't precisely describe the problem and callers need to act on it specifically. Otherwise, prefer a standard exception (`IllegalArgumentException`, `IllegalStateException`).

**Q60. Exception chaining?**
Wrap a lower-level cause to give context without losing the original:

```java
catch (SQLException e) {
    throw new DataAccessException("Failed to load customer " + id, e);
}
```

---

## 9. Generics

**Q61. Why generics?**
Compile-time type safety + readability. `List<String>` won't accept an `Integer`, and you don't need a cast on retrieval.

**Q62. What is type erasure?**
At compile time the JVM erases generic type information; at runtime `List<String>` and `List<Integer>` are both just `List`. You **cannot** check `if (list instanceof List<String>)` at runtime, and you can't `new T[10]`.

**Q63. Bounded type parameters?**
Restrict the allowable types:

```java
<T extends Number>           // T must be Number or a subclass
<T extends Comparable<T>>    // T must implement Comparable<T>
```

**Q64. What is a wildcard? `?` vs `? extends T` vs `? super T`?**
- `List<?>` — list of unknown type. You can read as `Object`, can't add (except `null`).
- `List<? extends Number>` — covariant: a list of Number or any subtype. You can read as `Number`. Can't add (compiler doesn't know exact subtype).
- `List<? super Integer>` — contravariant: a list of Integer or any supertype. You can add `Integer`. Reads come back as `Object`.

**Q65. PECS rule?**
**Producer Extends, Consumer Super.** If you only read from a generic structure, use `? extends`. If you only write, use `? super`. If both, use the exact type.

**Q66. Can you create a generic array?**
No — `new T[10]` is illegal (because of erasure). Workaround: `(T[]) new Object[10]` with a suppressed warning.

**Q67. Why can't you do `new T()` inside a generic class?**
At runtime there's no `T` (erasure). You'd need to pass a `Class<T>` and use `clazz.getDeclaredConstructor().newInstance()`.

**Q68. Generic method vs generic class?**
A generic class parameterizes the entire class (`class Box<T>`). A generic method parameterizes just that one method (`<T> T pick(List<T> list)`).

---

## 10. Collections framework

**Q69. The `Collection` hierarchy?**

```
Iterable
  └── Collection
       ├── List       (ordered, allows duplicates)    → ArrayList, LinkedList
       ├── Set        (unordered, no duplicates)      → HashSet, LinkedHashSet, TreeSet
       └── Queue      (FIFO)                          → LinkedList, ArrayDeque, PriorityQueue

Map (separate hierarchy, not a Collection)            → HashMap, LinkedHashMap, TreeMap, ConcurrentHashMap
```

**Q70. `ArrayList` vs `LinkedList`?**
- `ArrayList` — backed by a resizable array. O(1) random access, O(n) middle inserts/deletes.
- `LinkedList` — doubly-linked nodes. O(n) random access, O(1) inserts/deletes if you have the node ref.

In practice **`ArrayList` is almost always the right choice** — modern hardware loves contiguous memory; LinkedList's pointer-chasing is cache-hostile. Use `LinkedList` only when you specifically need a deque.

**Q71. How does `ArrayList` grow?**
When full and you `add`, it allocates a new array of size `oldSize + (oldSize >> 1)` (1.5×) and copies. Avoids frequent reallocation by amortizing growth.

**Q72. `HashSet` vs `LinkedHashSet` vs `TreeSet`?**
- `HashSet` — backed by a `HashMap`. No order. O(1) add/contains/remove.
- `LinkedHashSet` — preserves insertion order. Slightly more memory.
- `TreeSet` — backed by a `TreeMap`. Sorted (natural order or `Comparator`). O(log n) operations.

**Q73. How does `HashSet` ensure uniqueness?**
By using `hashCode` and `equals`. On `add`, it computes the hash to find a bucket, then uses `equals` to check existence.

**Q74. `Iterator` vs `ListIterator`?**
- `Iterator` — forward only, supports `hasNext`, `next`, `remove`.
- `ListIterator` — bidirectional (`previous`), can `set`/`add` during iteration.

**Q75. What's a `ConcurrentModificationException`?**
Thrown by fail-fast iterators when the underlying collection is modified during iteration (other than via the iterator's own `remove`). Use a `CopyOnWriteArrayList`, `ConcurrentHashMap`, or collect modifications and apply afterward.

**Q76. `Arrays.asList()` gotchas?**
- Returns a fixed-size list — `add`/`remove` throw `UnsupportedOperationException`.
- Backed by the original array — changes to either reflect in both.
- For a true mutable list: `new ArrayList<>(Arrays.asList(arr))` or `Arrays.stream(arr).collect(Collectors.toList())`.

**Q77. `List.of()` vs `Arrays.asList()`?**
- `List.of()` (Java 9+) — truly immutable, null-hostile.
- `Arrays.asList()` — fixed size but elements settable, allows nulls.

**Q78. Fail-fast vs fail-safe iterators?**
- **Fail-fast** — throw `ConcurrentModificationException` on structural modification (most JDK iterators).
- **Fail-safe** — iterate over a snapshot (`CopyOnWriteArrayList`, `ConcurrentHashMap`'s iterator). Reflects the state at iterator creation.

---

## 11. Map internals — `HashMap`, `LinkedHashMap`, `TreeMap`, `ConcurrentHashMap`

**Q79. How does `HashMap` work internally?**
1. An array of buckets (default size 16, must be a power of 2).
2. To `put(k, v)`: compute `key.hashCode()`, mix the high bits into the low bits, mask to bucket index.
3. If the bucket is empty, place a new `Node`. If occupied, walk the chain (linked list); if equal key found, replace value, else append.
4. **Java 8+**: when a bucket has more than 8 entries and the table size is ≥ 64, the chain converts to a **red-black tree** for O(log n) instead of O(n) lookups in pathological cases.
5. Resizes (rehashes) when `size > capacity * loadFactor` (default load factor 0.75).

**Q80. Why must a HashMap's capacity be a power of 2?**
So `index = hash & (capacity - 1)` works as a fast modulo. With a power of 2, the bitwise AND distributes evenly over the bucket count.

**Q81. What is the load factor?**
`size / capacity`. When it crosses the threshold (default 0.75), the map doubles capacity and rehashes. Lower = less collision, more memory; higher = more collision, less memory.

**Q82. `HashMap` vs `LinkedHashMap` vs `TreeMap`?**
- `HashMap` — no order, O(1) average.
- `LinkedHashMap` — preserves insertion order (or access order, with `accessOrder=true` — useful for LRU).
- `TreeMap` — sorted by key (natural or `Comparator`). O(log n).

**Q83. What's a `Hashtable` and should I use it?**
A legacy synchronized map (every method `synchronized`). Slow under contention. **Use `ConcurrentHashMap` instead** for thread-safe maps.

**Q84. `HashMap` vs `ConcurrentHashMap`?**
- `HashMap` — not thread-safe; concurrent modification can corrupt internal state.
- `ConcurrentHashMap` — thread-safe with fine-grained locking (Java 7) or CAS + node-level synchronization (Java 8+). Reads are mostly lock-free. Doesn't allow null keys or values (catches accidental ambiguity).

**Q85. Why doesn't `ConcurrentHashMap` allow null values?**
To avoid ambiguity: in `HashMap`, `get(k) == null` could mean "no key" or "key with null value." In a concurrent context, you might `containsKey()` to disambiguate, but the answer can change between calls. Forbidding null sidesteps the issue.

**Q86. What's the difference between `synchronizedMap` and `ConcurrentHashMap`?**
- `Collections.synchronizedMap(...)` — wraps a regular map; every method holds one lock. Compound iterations need explicit synchronization.
- `ConcurrentHashMap` — internally optimized for concurrency; iterators are weakly consistent, no `ConcurrentModificationException`.

**Q87. What does `WeakHashMap` do?**
Keys are held by weak references — when the GC frees a key, the entry is removed. Used for caches keyed by short-lived objects.

---

## 12. Comparable vs Comparator, sorting

**Q88. `Comparable` vs `Comparator`?**
- **`Comparable<T>`** — implemented by the class being compared (`int compareTo(T other)`). Defines the **natural ordering**.
- **`Comparator<T>`** — a separate object (`int compare(T a, T b)`). Provides external ordering — multiple comparators per class are fine.

**Q89. How is `Comparator` typically used today?**
Static factory chains:

```java
Comparator<Customer> byName = Comparator.comparing(Customer::getName);
Comparator<Customer> byNameThenAge = byName.thenComparing(Customer::getAge);
Comparator<Customer> reversed = byName.reversed();
```

**Q90. Sort signature?**
```java
list.sort(Comparator.comparing(Customer::getName));
Collections.sort(list);                                  // uses natural ordering (must be Comparable)
list.stream().sorted(byName).toList();
```

**Q91. What is the contract of `compareTo`?**
Must be:
- **Antisymmetric:** `sgn(a.compareTo(b)) == -sgn(b.compareTo(a))`.
- **Transitive:** if `a > b` and `b > c`, then `a > c`.
- **Consistent with equals** (recommended): `a.compareTo(b) == 0` iff `a.equals(b)`. Otherwise sorted sets/maps misbehave.

---

## 13. Wrappers, autoboxing, immutability

**Q92. What are wrapper classes?**
Object versions of primitives — `Integer`, `Long`, `Double`, `Boolean`, `Character`, etc. Needed because generics can't hold primitives (e.g., `List<int>` is invalid).

**Q93. Autoboxing/unboxing?**
Compiler-inserted conversion: `Integer i = 5;` boxes; `int x = i;` unboxes. Convenient but has gotchas:
- Unboxing `null` → `NullPointerException`.
- Performance — autoboxing in hot loops creates garbage.

**Q94. The `Integer` cache?**
`Integer.valueOf(int)` caches values from `-128` to `127` (configurable upper bound). So `Integer a = 100; Integer b = 100;` makes `a == b` true, but `Integer a = 200; Integer b = 200;` makes `a == b` false. Always use `.equals` for comparing wrapper values.

**Q95. Are wrapper classes immutable?**
Yes — all primitive wrappers (`Integer`, `Long`, etc.) and `String`, `BigDecimal`, `BigInteger`, `LocalDate`, etc.

**Q96. Why is immutability good?**
Thread safety without synchronization, safe HashMap keys, easier reasoning, defensive copies unnecessary.

**Q97. How do you make a class immutable?**
1. `final` class.
2. All fields `private final`.
3. No setters.
4. Defensive copies of mutable fields in constructors and getters.
5. Initialize all fields in the constructor.

---

## 14. `java.time` (modern date/time API)

**Q98. Why was `java.time` added in Java 8?**
To replace `java.util.Date`/`Calendar`, which were mutable, not thread-safe, had a 0-based month, and conflated date and time concepts.

**Q99. Key types?**
- `LocalDate` — date without time or zone (2026-01-15).
- `LocalTime` — time without date or zone.
- `LocalDateTime` — date+time without zone.
- `ZonedDateTime` — date+time with zone.
- `Instant` — UTC timestamp (machine time).
- `Duration` — amount of time on the timeline (seconds/nanos).
- `Period` — calendar amount (years/months/days).
- `YearMonth`, `MonthDay` — partial calendar values.

**Q100. `Instant` vs `LocalDateTime` — when to use which?**
- `Instant` — for timestamps (logs, events, "now"). Always UTC. Use this for storage and APIs.
- `LocalDateTime` — for human-facing wall-clock values without a zone (e.g., "the meeting is at 3pm somewhere").

**Q101. Are `java.time` types immutable and thread-safe?**
Yes, all of them. Methods like `plusDays(7)` return a new instance.

**Q102. Are they `Comparable`?**
Yes — all the types in `java.time` implement `Comparable`, so they sort naturally.

---

## 15. Multithreading and concurrency basics

**Q103. Process vs thread?**
A process is an OS-level isolated execution with its own memory. A thread is a unit of execution **within** a process; threads share the process's heap.

**Q104. How do you create a thread?**
- `extends Thread` and override `run()`.
- `implements Runnable` (preferred — composition over inheritance).
- `Callable<V>` returns a value via `Future`.
- Modern: `Executors.newFixedThreadPool(...)` or `CompletableFuture.runAsync(...)`.

**Q105. `Thread.start()` vs `Thread.run()`?**
- `start()` — schedules the thread; the JVM calls `run` on the new thread.
- `run()` — just calls the method on the **current** thread. Almost always a bug if you call `run()` directly.

**Q106. What's a daemon thread?**
A thread that doesn't prevent JVM exit. The JVM dies when only daemon threads are left. Use for background bookkeeping (GC threads, timer threads) that shouldn't keep the app alive.

**Q107. Thread states?**
`NEW` → `RUNNABLE` (running or ready) → `BLOCKED` (waiting on a monitor) / `WAITING` (`wait()`, `join()`) / `TIMED_WAITING` (`sleep()`, timed `wait()`) → `TERMINATED`.

**Q108. `wait()` vs `sleep()`?**
- `wait()` — releases the monitor lock, waits to be notified. Must be inside `synchronized`.
- `sleep()` — pauses the thread; does **not** release any locks.

**Q109. `notify()` vs `notifyAll()`?**
- `notify()` wakes one arbitrary waiting thread.
- `notifyAll()` wakes all of them; they then race for the lock.
Prefer `notifyAll` — `notify` is correct only when you can prove no waiter would be missed.

**Q110. What's a deadlock?**
Two or more threads each holding a lock and waiting for one another. Classic example:
- Thread A holds lock1, wants lock2.
- Thread B holds lock2, wants lock1.

Avoid by acquiring locks in a consistent global order, using `tryLock` with timeout, or designing lock-free.

**Q111. What's a livelock?**
Threads keep changing state in response to each other but never make progress (like two people stepping aside in a hallway and blocking each other).

**Q112. What's a race condition?**
Two threads access shared mutable state concurrently, and at least one writes — without synchronization the result depends on interleaving.

---

## 16. Synchronization, locks, atomic classes

**Q113. What does `synchronized` do?**
Acquires the intrinsic lock (monitor) of an object. Mutual exclusion + visibility. Forms:
- `synchronized` method on an instance — locks `this`.
- `synchronized` static method — locks the `Class` object.
- `synchronized (obj) { ... }` block — locks `obj`.

**Q114. Why prefer block-level synchronization?**
You hold the lock only as long as necessary — better throughput.

**Q115. `synchronized` vs `ReentrantLock`?**

| | `synchronized` | `ReentrantLock` |
|---|---|---|
| Acquisition | Intrinsic, scoped | Manual (`lock()`/`unlock()`) |
| Tryable | No | `tryLock()` with timeout |
| Interruptible | No (legacy) | `lockInterruptibly()` |
| Fair? | No | Optional |
| Multiple condition variables | No (one wait set) | Yes (`newCondition()`) |
| Read/write distinction | No | `ReentrantReadWriteLock` |

Use `synchronized` for simple cases; `ReentrantLock` when you need fairness, timeouts, multiple conditions, or read/write splits.

**Q116. What is the Java Memory Model (JMM)?**
The set of rules defining when a write by one thread becomes visible to another. Key concepts: **happens-before**, **synchronizes-with**, **visibility**, **atomicity**, **ordering**.

**Q117. Happens-before — why does it matter?**
Without it, the compiler/CPU may reorder reads and writes for performance, breaking your assumptions. Constructs that establish happens-before:
- Program order within a thread.
- Releasing a monitor (exiting `synchronized`) happens-before subsequent acquisition by another thread.
- Writes to a `volatile` happen-before subsequent reads.
- `Thread.start()` happens-before the started thread's first action.
- A thread's last action happens-before another thread's `t.join()` returning.

**Q118. Atomic classes — what and why?**
`AtomicInteger`, `AtomicLong`, `AtomicReference<T>`, etc. Provide lock-free atomic operations using **CAS (compare-and-swap)** CPU instructions. Faster than `synchronized` for simple counters or flags.

```java
AtomicInteger counter = new AtomicInteger();
counter.incrementAndGet();              // atomic
counter.compareAndSet(expected, value); // atomic CAS
```

**Q119. `i++` is not atomic. Why?**
It's three operations: read `i`, add 1, write back. Two threads can interleave and lose updates. Use `AtomicInteger.incrementAndGet()` or `synchronized`.

**Q120. What is `ThreadLocal`?**
Per-thread storage. Each thread has its own value. Used for things like Spring's `SecurityContextHolder`, MDC (logging), or per-thread `SimpleDateFormat` instances. **Be careful in thread pools** — values persist across tasks unless cleared.

---

## 17. `ExecutorService`, `Future`, `CompletableFuture`

**Q121. Why `ExecutorService` instead of raw threads?**
- Decouples task submission from thread management.
- Reuses threads (pool) — much cheaper than creating threads per task.
- Handles queuing, shutdown, and lifecycle.

**Q122. Common executor types?**
- `Executors.newFixedThreadPool(N)` — fixed N threads.
- `Executors.newCachedThreadPool()` — grows on demand, kills idle threads. Caution: unbounded.
- `Executors.newSingleThreadExecutor()` — serial execution.
- `Executors.newScheduledThreadPool(N)` — for scheduled tasks.
- `Executors.newVirtualThreadPerTaskExecutor()` (Java 21) — virtual threads.

In production, prefer constructing `ThreadPoolExecutor` directly so you control the queue, rejection policy, and core/max sizes.

**Q123. `Runnable` vs `Callable`?**
- `Runnable` — no return value, can't throw checked exceptions.
- `Callable<V>` — returns a value, can throw checked exceptions. Submitted to `ExecutorService`, returns a `Future<V>`.

**Q124. What's a `Future`?**
A handle on an asynchronous result. `future.get()` blocks until the task completes (or throws if it failed). Limitations: can't compose, can't add a callback — that's why `CompletableFuture` was added.

**Q125. `CompletableFuture` — what's it good for?**
A composable async primitive. You can chain (`thenApply`, `thenCompose`), combine (`thenCombine`), handle errors (`exceptionally`, `handle`), and run callbacks. Pattern:

```java
CompletableFuture.supplyAsync(() -> fetchUser(id))
    .thenCompose(user -> fetchOrders(user.id()))
    .thenApply(this::summarize)
    .exceptionally(ex -> fallback());
```

**Q126. How do you shut down an `ExecutorService`?**
- `shutdown()` — no new tasks accepted; existing tasks complete.
- `shutdownNow()` — interrupts running tasks, returns the queue.
- Always wait with `awaitTermination(timeout, unit)` to ensure cleanup.

**Q127. What is a `RejectedExecutionException`?**
Thrown when a `ThreadPoolExecutor` is shut down or its queue is full and the rejection policy is `AbortPolicy` (default). Tune `RejectedExecutionHandler` (`CallerRunsPolicy`, `DiscardPolicy`, etc.) to your needs.

---

## 18. Virtual threads (Java 21)

**Q128. What are virtual threads?**
Lightweight user-mode threads scheduled by the JVM onto a small pool of carrier OS threads. Cheap to create — millions concurrently.

**Q129. When are they useful?**
**Blocking I/O** — database calls, REST calls, file I/O. Each request gets its own virtual thread, blocks happily, and the carrier is free to run other virtual threads. The throughput limit becomes the downstream system, not your thread count.

**Q130. When are they NOT useful?**
- **CPU-bound work** — virtual threads don't make CPU faster; you're still bound by cores.
- Heavy use of `synchronized` blocks holding non-trivial resources — until Java 24 these *pinned* the carrier; Java 24 ([JEP 491](https://openjdk.org/jeps/491)) eliminated the pinning issue.
- Heavy `ThreadLocal` use — millions of virtual threads with thick ThreadLocals = memory blow-up. Switch to **scoped values** (Java 21 preview).

**Q131. How do you use them?**
```java
Thread.startVirtualThread(() -> doWork());

try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    executor.submit(this::handleRequest);
}
```

In Spring Boot 3.2+: `spring.threads.virtual.enabled=true`.

**Q132. Virtual threads vs reactive programming?**
Both solve "many concurrent connections with blocking I/O." Virtual threads keep your code looking synchronous; reactive forces a callback/stream model. For most CRUD-style services, virtual threads are simpler and just as scalable.

---

## 19. JVM architecture and memory model

**Q133. JVM memory areas?**

```
┌─────────────────────────────────────────────────────────┐
│                       JVM Process                       │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌─────────┐  │
│  │ Heap     │  │ Stack    │  │ Method   │  │ PC      │  │
│  │ (objects)│  │ (per     │  │ Area /   │  │ Reg     │  │
│  │          │  │  thread) │  │ Metaspace│  │ (per    │  │
│  └──────────┘  └──────────┘  └──────────┘  │  thread)│  │
│   ┌────────────┐                           └─────────┘  │
│   │ Native     │                                        │
│   │ Method Stk │                                        │
│   └────────────┘                                        │
└─────────────────────────────────────────────────────────┘
```

- **Heap** — all objects. Shared across threads. Subdivided into Young (Eden + Survivor) and Old generation.
- **Stack** — per-thread. Holds method frames (local variables, partial results, return address).
- **Method Area / Metaspace** — class metadata, method bytecode, runtime constant pool. Off-heap since Java 8 (replaced PermGen).
- **PC Register** — per-thread; current instruction.
- **Native Method Stack** — for native (JNI) calls.

**Q134. Stack vs heap?**
- **Stack** — fast, small, per-thread, holds primitives and references. Frees automatically when method returns.
- **Heap** — larger, GC-managed, shared. Holds all objects.

**Q135. `StackOverflowError` vs `OutOfMemoryError`?**
- `StackOverflowError` — stack ran out of space. Usually unbounded recursion.
- `OutOfMemoryError: Java heap space` — heap exhausted. Memory leak or insufficient `-Xmx`.
- `OutOfMemoryError: Metaspace` — too many classes loaded (often dynamic class loading without unloading).

**Q136. PermGen vs Metaspace?**
PermGen was a fixed-size region in the heap holding class metadata; it routinely OOM'd. Java 8 replaced it with Metaspace, which lives in **native memory** and grows dynamically (limited by `-XX:MaxMetaspaceSize`).

**Q137. JIT compilation?**
The JVM starts interpreting bytecode, profiles hot methods, and progressively optimizes them with the JIT (Just-In-Time) compiler — typically C1 (fast warm-up) followed by C2 (heavy optimization). The result is native code rivaling C++ in steady-state for long-running apps.

**Q138. What's `-Xms` and `-Xmx`?**
- `-Xms` — initial heap size.
- `-Xmx` — max heap size.
Set both to the same value in containerized environments to avoid heap-resizing overhead and surprises.

**Q139. AOT vs JIT?**
- **JIT** — compile at runtime. Slow startup, fast steady-state.
- **AOT** (Ahead-of-Time, e.g., GraalVM Native Image) — compile to native at build time. Fast startup, lower memory; reflection/dynamic features need configuration.

---

## 20. Garbage collection

**Q140. How does GC work in broad strokes?**
The garbage collector identifies objects no longer reachable from "GC roots" (active threads, static fields, JNI references) and reclaims their memory. Modern GCs split the heap into generations on the principle that **most objects die young**.

**Q141. Generational hypothesis?**
- **Young generation** — most objects die quickly. Frequent, fast collections (minor GC) using copying.
- **Old generation** — objects that survive long enough get promoted. Less frequent, more expensive (major / full GC).

**Q142. Common collectors?**
- **Serial GC** — single-threaded. Tiny heaps, embedded.
- **Parallel GC** — throughput-oriented, multi-threaded. Was the default through Java 8.
- **G1 GC (Garbage-First)** — region-based, low-pause oriented. Default since Java 9.
- **ZGC** — sub-millisecond pauses, scales to TBs. Concurrent. Java 11+ (production-ready in 15+).
- **Shenandoah** — similar goals to ZGC. Red Hat / OpenJDK.

For most server apps on Java 17+, G1 (default) is fine. Switch to ZGC/Shenandoah if pause time matters more than throughput.

**Q143. Strong, soft, weak, phantom references?**
- **Strong** — normal references; objects can't be collected while reachable.
- **Soft** — `SoftReference<T>`. Cleared at GC's discretion when memory is low. Used for caches.
- **Weak** — `WeakReference<T>`. Cleared at the next GC. Used for `WeakHashMap`, ThreadLocal references.
- **Phantom** — `PhantomReference<T>`. Used for cleanup actions; you only know the object was GC'd, never get the reference.

**Q144. What is a memory leak in Java?**
Objects you no longer use but the GC can't reclaim because something still holds a strong reference. Common culprits:
- Static collections that grow without bound.
- Listeners not deregistered.
- ThreadLocal values not cleared in pooled threads.
- `HashMap` keys that mutate after insertion.
- `inner` classes holding implicit references to the outer class.

**Q145. What is "stop-the-world"?**
A GC phase during which all application threads are paused. Modern collectors minimize STW pauses; ZGC/Shenandoah aim for sub-ms pauses.

---

## 21. Class loading and reflection

**Q146. Class loaders?**
Hierarchy:
1. **Bootstrap** — loads core JDK (`java.lang.*`).
2. **Platform** (Java 9+) / **Extension** (pre-9) — JDK extension modules.
3. **System / Application** — your classpath.
4. **Custom** — application-defined (e.g., web app, hot-reload tools).

Class loading is **lazy** — a class is loaded the first time it's referenced.

**Q147. Parent delegation model?**
A loader first asks its **parent** to load a class; only if the parent fails does it try itself. Prevents your code from substituting a malicious `java.lang.String`.

**Q148. What is reflection?**
Inspecting and manipulating classes, methods, and fields at runtime via the `java.lang.reflect` API.

```java
Class<?> clazz = Class.forName("com.example.Foo");
Method m = clazz.getDeclaredMethod("doIt", String.class);
m.setAccessible(true);
m.invoke(instance, "arg");
```

**Q149. Trade-offs of reflection?**
- **Cost** — slower than direct calls (though JIT helps).
- **Safety** — bypasses access checks (`setAccessible`), breaks encapsulation.
- **Tooling** — confuses static analyzers.

Use only when necessary (frameworks, serialization). Don't reach for it for ordinary code.

**Q150. What about annotations?**
Annotations are metadata. Define with `@interface`. Set retention with `@Retention` (SOURCE, CLASS, RUNTIME) and target with `@Target`. Frameworks like Spring read RUNTIME-retained annotations via reflection to wire beans, apply transactions, etc.

---

## 22. Java 8 features — lambdas, streams, `Optional`, default methods

**Q151. What is a lambda?**
A concise way to write an instance of a functional interface. Syntactic sugar:

```java
Runnable r = () -> System.out.println("hi");
Comparator<String> cmp = (a, b) -> a.compareTo(b);
Function<Integer, Integer> doubled = n -> n * 2;
```

Lambdas are not just anonymous classes — they use `invokedynamic` and don't generate `.class` files for each lambda.

**Q152. What is a functional interface?**
An interface with **exactly one abstract method**. The `@FunctionalInterface` annotation enforces this at compile time. Examples: `Runnable`, `Callable`, `Supplier<T>`, `Function<T,R>`, `Predicate<T>`, `Consumer<T>`.

**Q153. Method references?**
Shorthand for lambdas that just call an existing method:

```java
list.forEach(System.out::println);             // s -> System.out.println(s)
names.stream().map(String::toUpperCase);       // s -> s.toUpperCase()
list.stream().map(MyClass::staticMethod);      // s -> MyClass.staticMethod(s)
list.stream().map(Customer::new);              // s -> new Customer(s)
```

**Q154. What is a Stream?**
A pipeline of operations on a sequence of elements. Lazy, functional, and supports parallelism. **Not a collection** — it doesn't store data.

```java
list.stream()
    .filter(c -> c.isActive())
    .map(Customer::getName)
    .sorted()
    .toList();
```

**Q155. Intermediate vs terminal operations?**
- **Intermediate** — return a new stream (`filter`, `map`, `flatMap`, `sorted`, `peek`, `distinct`). Lazy.
- **Terminal** — produce a result (`forEach`, `collect`, `reduce`, `count`, `findFirst`, `toList`). Eager.

A stream is consumed once; you can't reuse it.

**Q156. `map` vs `flatMap`?**
- `map` — 1-to-1 transformation. `Stream<List<X>>` stays nested.
- `flatMap` — 1-to-many, flattened. `Stream<List<X>>` becomes `Stream<X>`.

**Q157. Stream `reduce`?**
Combines elements into a single value:

```java
int sum = numbers.stream().reduce(0, Integer::sum);
Optional<Customer> oldest = customers.stream().reduce((a, b) -> a.getAge() > b.getAge() ? a : b);
```

**Q158. `Collectors` — what are the common ones?**
- `toList()`, `toSet()`, `toMap(keyFn, valueFn)`.
- `groupingBy(classifier)` → `Map<K, List<V>>`.
- `partitioningBy(predicate)` → `Map<Boolean, List<V>>`.
- `joining(separator)` → `String`.
- `counting()`, `summingInt()`, `averagingDouble()`.

**Q159. Parallel streams — when?**
- The work per element is **expensive enough** to overcome the overhead of splitting/joining.
- The pipeline is **stateless** and **side-effect-free**.
- The source splits cheaply (`ArrayList` does, `LinkedList` doesn't).
- You're **not** in a server thread that's already pooled — parallel streams use the common `ForkJoinPool`, which is shared across the JVM.

In a typical request-handler context, **avoid parallel streams**. Prefer explicit `ExecutorService`s.

**Q160. What is `Optional`?**
A container that may or may not hold a non-null value. Forces callers to think about absence.

```java
Optional<Customer> opt = repo.findById(id);
opt.map(Customer::getName).ifPresent(System.out::println);
String name = opt.map(Customer::getName).orElse("unknown");
```

**Anti-patterns:**
- `Optional` as a method **parameter** — use overloading or default values.
- `Optional` as a **field** — use `null` or a sentinel.
- `Optional<List<X>>` — return an empty list, not Optional of a list.

**Q161. `default` methods on interfaces — why?**
To extend an interface (e.g., `Iterable.forEach`, `Stream.toList()` in Java 16) without breaking every existing implementation. Default methods provide a fallback implementation.

**Q162. Diamond conflict on default methods?**
If a class implements two interfaces with the same default method, the compiler errors and forces you to override and pick one explicitly:

```java
class C implements A, B {
    @Override public void foo() { A.super.foo(); }
}
```

---

## 23. Modern Java features — records, sealed, pattern matching, text blocks, switch expressions

**Q163. What is a `record`? (Java 16+)**
A compact, immutable data class. The compiler generates a canonical constructor, accessors, `equals`, `hashCode`, and `toString`.

```java
public record Point(int x, int y) {}
```

Use cases: DTOs, value objects, multi-value return.

**Q164. Records limitations?**
- All fields are `final`.
- Can't extend a class (records implicitly extend `java.lang.Record`).
- Can implement interfaces.
- Can have static fields, static methods, instance methods, custom constructors.

**Q165. Compact constructor on a record?**
```java
public record Range(int min, int max) {
    public Range {                                    // compact ctor
        if (min > max) throw new IllegalArgumentException();
    }
}
```

Validation runs before fields are assigned.

**Q166. What are sealed classes? (Java 17+)**
Restrict who can extend a class or implement an interface:

```java
public sealed interface Shape permits Circle, Square, Rectangle {}
public final class Circle implements Shape { ... }
public final class Square implements Shape { ... }
public non-sealed class Rectangle implements Shape { ... }
```

Lets the compiler reason about exhaustive `switch` over sub-types — great with pattern matching.

**Q167. Pattern matching for `instanceof` (Java 16+)?**
```java
if (obj instanceof Customer c) {
    System.out.println(c.getName());     // c is bound and typed
}
```

No more `obj instanceof Customer && ((Customer) obj).getName().equals("..."`).

**Q168. Pattern matching for `switch` (Java 21)?**
```java
return switch (shape) {
    case Circle c    -> Math.PI * c.radius() * c.radius();
    case Square s    -> s.side() * s.side();
    case Rectangle r -> r.width() * r.height();
};
```

Combined with sealed types, the compiler verifies exhaustiveness.

**Q169. `switch` expression vs statement?**
Expression — returns a value, uses `->`, no fall-through:
```java
String day = switch (n) {
    case 1, 2, 3, 4, 5 -> "weekday";
    case 6, 7          -> "weekend";
    default            -> "?";
};
```

**Q170. Text blocks?**
Multi-line string literals with sane indentation handling:

```java
String json = """
    {
      "name": "Alice",
      "age":  30
    }
    """;
```

Common indentation is stripped. No more chained `+ "\n"`.

**Q171. `var` (Java 10+)?**
Local-variable type inference. The compiler infers the declared type from the initializer:

```java
var customer = new Customer("Alice");          // Customer
var list = new ArrayList<String>();            // ArrayList<String>
```

Limitations: only for local variables, not fields/parameters/return types. Don't use it when readability suffers.

**Q172. Sequenced collections (Java 21)?**
New interfaces (`SequencedCollection`, `SequencedSet`, `SequencedMap`) that unify operations on collections with a defined order: `getFirst`, `getLast`, `addFirst`, `addLast`, `reversed`. Implemented by `List`, `LinkedHashSet`, `Deque`, `LinkedHashMap`, etc.

---

## 24. Design patterns

**Q173. Singleton — how to implement properly in Java?**
Best modern way: an `enum`.
```java
public enum Singleton {
    INSTANCE;
    public void doStuff() { ... }
}
```

Why: thread-safe, lazy, immune to serialization and reflection attacks, no boilerplate.

The "lazy double-checked locking" pattern works but requires `volatile` on the field.

**Q174. Factory method?**
A static method that creates objects, hiding the concrete type:

```java
public static List<T> immutableCopy(Collection<T> src) {
    return List.copyOf(src);
}
```

`Optional.of`, `List.of`, `Stream.of` are factory methods. Useful when:
- You want to name the constructor.
- You want to return cached/shared instances.
- You don't want to expose the concrete type.

**Q175. Builder?**
For objects with many optional fields. Construction looks like:
```java
Pizza p = new Pizza.Builder()
    .size(LARGE)
    .topping(PEPPERONI)
    .topping(MUSHROOMS)
    .build();
```

Tradeoff: more boilerplate vs cleaner construction. Lombok's `@Builder` and records (with copy methods) reduce the boilerplate.

**Q176. Strategy?**
Encapsulate an algorithm in an object so it can be swapped at runtime. Spring's `PasswordEncoder` is a strategy: same interface, multiple implementations (`BCrypt`, `Argon2`, etc.).

**Q177. Observer / Publisher-Subscriber?**
One object's state change notifies many. In modern Java: `PropertyChangeListener`, `Flow.Publisher` (reactive streams), or just `ApplicationEventPublisher` in Spring.

**Q178. Decorator?**
Wraps an object to add behavior without modifying it. Java IO is decorator-heavy: `new BufferedReader(new InputStreamReader(new FileInputStream(...)))`.

**Q179. Adapter?**
Wraps an incompatible interface to make it look like the one you need. Example: `Arrays.asList(arr)` adapts an array to a `List` interface.

**Q180. Proxy?**
A surrogate that controls access to another object. Spring's transactional/security/cache infrastructure is built on dynamic proxies (JDK or CGLIB).

**Q181. Template method?**
Define the skeleton of an algorithm in a superclass; let subclasses override specific steps. Spring's `JdbcTemplate.query(...)` is a template method.

**Q182. DAO / Repository?**
Encapsulates data-access logic behind a well-defined interface. Spring Data JPA is a repository implementation.

**Q183. Dependency Injection?**
Pass dependencies in (constructor/setter/field) instead of constructing them inside. Spring's IoC container is the framework that automates this for you.

---

## 25. SOLID principles

**Q184. What does SOLID stand for?**
- **S**ingle Responsibility — a class should have one reason to change.
- **O**pen/Closed — open for extension, closed for modification.
- **L**iskov Substitution — subtypes must be substitutable for their base type without breaking the program's correctness.
- **I**nterface Segregation — many small, focused interfaces beat one big one.
- **D**ependency Inversion — depend on abstractions, not concrete implementations.

**Q185. Concrete example for each?**

- **SRP**: a `RewardsService` shouldn't also send emails — extract `EmailService`.
- **OCP**: instead of adding `else if` branches for new payment methods, define a `PaymentProcessor` interface and add new implementations.
- **LSP**: if `Bird` has `fly()`, then `Penguin extends Bird` violates LSP. Better: `FlyingBird` and `Bird`.
- **ISP**: don't make an `IUser` with 30 methods. Split: `Authenticatable`, `Auditable`, `Deletable`.
- **DIP**: a service depends on `CustomerRepository` (interface), not on `JpaCustomerRepository` (concrete) — swap for a mock in tests.

---

## 26. Miscellaneous / common gotchas

**Q186. `==` vs `.equals` for objects — when can it bite?**
For Strings and wrapper classes specifically — small Integers and pooled Strings make `==` "work" sometimes. The bug surfaces only on edge cases. **Always use `.equals` for object equality.**

**Q187. Null safety?**
- Use `Optional` for return values that may be absent.
- `Objects.requireNonNull(x, "x must not be null")` to fail fast at boundaries.
- `Map.of(...)` and `List.of(...)` reject nulls, surfacing problems early.
- Static analyzers (NullAway, IntelliJ inspections) catch a lot of NPE risk.

**Q188. What does `final` on a method parameter mean?**
The parameter can't be reassigned inside the method. No effect on the caller. Some teams enforce it stylistically — for clarity, especially in lambdas.

**Q189. Pass-by-value or pass-by-reference?**
**Java is always pass-by-value.** What's passed for objects is the value of the **reference** — which is a copy. So you can mutate the object the reference points to (visible to the caller), but reassigning the parameter inside the method does not affect the caller's variable.

**Q190. Difference between a Java program and a Java application?**
Mostly terminology. A "program" is any compilable .java; an "application" usually has a `main`, runs as a process, and has a lifecycle.

**Q191. Compile-time vs runtime?**
- **Compile-time** — what the compiler can verify (types, method existence, generic constraints).
- **Runtime** — what's known only when the JVM is executing (actual class types via dynamic dispatch, reflection, classpath state).

**Q192. What's the classpath?**
The set of locations the JVM searches for classes (directories, JARs). Set with `-cp` or `CLASSPATH` env var. In Spring Boot fat JARs, the classpath is the bundled `BOOT-INF/lib/*.jar`.

**Q193. JDK vs JRE vs JVM?**
- **JVM** — the runtime engine that executes bytecode.
- **JRE** — JVM + standard libraries. Runs Java apps but can't compile.
- **JDK** — JRE + compiler (`javac`) + tools (`jar`, `javadoc`, `jdb`, `jshell`). Develop with JDK; run with JRE (in practice, JDK everywhere now since the JRE is no longer distributed separately).

**Q194. Bytecode portability — what does "write once, run anywhere" mean?**
`javac` produces platform-independent **bytecode** (`.class`). A platform-specific JVM interprets/compiles it for that machine. The same `.jar` runs on Linux, macOS, Windows.

**Q195. What's an `@FunctionalInterface`?**
A marker that declares the interface should have exactly one abstract method. Helps the compiler enforce the constraint and lets readers know it's lambda-friendly.

**Q196. What's the difference between `path` and `package`?**
- **Path** — filesystem location (`/Users/me/project/src/com/example/Foo.java`).
- **Package** — Java namespace (`com.example`). Convention: package mirrors the directory structure under `src/main/java`.

**Q197. What's `serialVersionUID`?**
A version identifier for `Serializable` classes. If absent, Java computes one from the class's structure. If the structure changes between serialization and deserialization and the IDs don't match, you get `InvalidClassException`. **Always declare it explicitly** if you serialize.

**Q198. `Comparable` vs `Cloneable` vs `Serializable` — what kind of interfaces are these?**
`Cloneable` and `Serializable` are **marker interfaces** — no methods, just a flag for the JVM/JDK. `Comparable<T>` is a real functional interface with `compareTo`.

**Q199. What's the difference between `extends` and `implements`?**
- `extends` — class inheritance (single) or interface-extends-interface (multiple).
- `implements` — class declares it implements an interface (multiple allowed).

**Q200. What's `Class<T>`?**
The metadata object for a type. `obj.getClass()` returns it; `MyClass.class` is the literal. Useful for reflection, type tokens (`new TypeReference<Map<String, Customer>>(){}`), and generic factory methods.

---

## How to use this list

1. **Skim top-to-bottom once.** Mark every question you can't answer in 30 seconds.
2. **Drill** the marked sections — these are your weak spots.
3. The **Why-it-matters** parts (e.g., the contract of `equals/hashCode`, the JMM rules around `volatile`) are the kinds of follow-ups that separate "memorized" from "understood."
4. Pair this doc with the project walkthrough (`01`) and the scenario doc (`05`) — together they cover what most Java + Web API interviews ask.

You've got this.
