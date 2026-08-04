# 10 — Java 8 to 21 Features: Concepts

## What This Topic Covers
- Java 8 (the big one): lambdas, streams, Optional, method references, CompletableFuture, Date/Time
- Java 11 (LTS): String methods, var (Java 10), HttpClient
- Java 17 (LTS): records, sealed classes, pattern matching for instanceof
- Java 21 (LTS): virtual threads, sequenced collections, pattern matching for switch, record patterns

Read time: ~30 min.

---

## 1. Lambdas (Java 8)

```java
Comparator<String> c = (a, b) -> a.compareTo(b);
Runnable r = () -> System.out.println("hi");
```

A lambda is an instance of a **functional interface** (interface with exactly one abstract method).

### Core functional interfaces

| Interface | Method | Use |
|---|---|---|
| `Predicate<T>` | `boolean test(T)` | Filter / condition |
| `Function<T,R>` | `R apply(T)` | Transform |
| `Consumer<T>` | `void accept(T)` | Side-effect |
| `Supplier<T>` | `T get()` | Produce |
| `BiFunction<T,U,R>` | `R apply(T,U)` | Two inputs |

---

## 2. Stream API (Java 8)

**Lazy pipeline**: source → intermediate ops → terminal op.

Intermediate (lazy): `filter`, `map`, `flatMap`, `sorted`, `distinct`, `limit`, `skip`, `peek`.
Terminal (eager): `collect`, `forEach`, `reduce`, `count`, `findFirst`, `anyMatch`, `min`, `max`, `toArray`.

```java
List<String> result = words.stream()
    .filter(s -> s.length() > 3)
    .map(String::toUpperCase)
    .sorted()
    .collect(Collectors.toList());

// groupingBy
Map<Integer, List<String>> byLen = words.stream()
    .collect(Collectors.groupingBy(String::length));

// counting
Map<String, Long> freq = words.stream()
    .collect(Collectors.groupingBy(w -> w, Collectors.counting()));

// reduce
int sum = nums.stream().reduce(0, Integer::sum);
```

**map vs flatMap**: map is 1-to-1; flatMap flattens nested streams (1-to-many).

**Streams are one-shot.** Calling another op after a terminal throws `IllegalStateException`.

---

## 3. Optional<T> (Java 8)

```java
Optional.ofNullable(value)               // empty if null
opt.orElse("default")                    // eager
opt.orElseGet(() -> compute())           // lazy (preferred for expensive defaults)
opt.orElseThrow()                        // NoSuchElementException (Java 10)
opt.map(s -> s.length())                 // transform
opt.filter(s -> !s.isEmpty())            // keep or discard
opt.ifPresent(System.out::println)
opt.ifPresentOrElse(consumer, runnable)  // Java 9
```

**Avoid**: Optional fields, parameters, in collections. Use only as a return type.

---

## 4. Method References (Java 8)

| Form | Example |
|---|---|
| Static | `Integer::parseInt` |
| Bound instance | `obj::method` |
| Unbound instance | `String::toUpperCase` |
| Constructor | `ArrayList::new` |

---

## 5. CompletableFuture (Java 8)

```java
CompletableFuture<Integer> cf = CompletableFuture
    .supplyAsync(() -> fetch())
    .thenApply(s -> s.length())          // sync transform
    .thenCompose(n -> doNextAsync(n))    // async transform
    .exceptionally(ex -> 0);

CompletableFuture.allOf(cf1, cf2).join();   // wait for all
```

**thenApply vs thenCompose**: same as map vs flatMap.

---

## 6. Date/Time API (Java 8 — JSR-310)

| Class | Holds |
|---|---|
| `LocalDate` | Date only |
| `LocalTime` | Time only |
| `LocalDateTime` | Date+time, no zone |
| `ZonedDateTime` | Date+time+zone |
| `Instant` | Timestamp (epoch) |
| `Duration` | Time amount (h/m/s) |
| `Period` | Date amount (y/m/d) |

All immutable, thread-safe. Replaces broken `Date`/`Calendar`.

---

## 7. var (Java 10)

```java
var list = new ArrayList<String>();    // inferred ArrayList<String>
for (var entry : map.entrySet()) { ... }
```

Local variable type inference. **Still statically typed** — the compiler knows the type. Cannot use for fields, params, return types, no-initializer, null-init.

---

## 8. Java 11 (LTS) Highlights

- **String.isBlank/strip/lines/repeat**:
  ```java
  "  ".isBlank()             // true
  "  hi  ".strip()           // "hi" (Unicode-aware vs trim() ASCII-only)
  ```
- **Predicate.not()**: `list.stream().filter(Predicate.not(String::isBlank))`
- **HttpClient (standard)**: replaces HttpURLConnection
- **Files.readString / writeString**: one-shot file I/O
- **Optional.isEmpty()**

---

## 9. Records (Java 16 standard)

Transparent immutable data carriers:

```java
record Point(double x, double y) {
    Point {
        if (x < 0) throw new IllegalArgumentException();   // compact constructor
    }
    double distance() { return Math.sqrt(x*x + y*y); }
}
```

Auto-generates: canonical constructor, accessors (`x()`, `y()` — NOT getX), `equals/hashCode/toString`. Implicitly final. Can't extend a class (extends `java.lang.Record`); CAN implement interfaces.

Best for DTOs, value objects.

---

## 10. Pattern Matching (Java 16+ instanceof, Java 21+ switch)

```java
// instanceof with pattern variable
if (obj instanceof String s) {
    System.out.println(s.length());     // s typed as String, no cast
}

// Pattern matching for switch (Java 21 standard)
String s = switch (obj) {
    case Integer i when i < 0 -> "negative";
    case String str           -> "string: " + str;
    case null                 -> "null";
    default                   -> "other";
};

// Record patterns (Java 21)
if (obj instanceof Point(double x, double y)) { ... }

// In switch
String s = switch (obj) {
    case Point(double x, double y) when x == 0 && y == 0 -> "origin";
    case Point(double x, double y)                       -> "(" + x + "," + y + ")";
    default                                              -> "?";
};
```

---

## 11. Sealed Classes (Java 17 standard)

```java
sealed interface Shape permits Circle, Rectangle, Triangle {}

final class Circle    implements Shape { ... }
final class Rectangle implements Shape { ... }
final class Triangle  implements Shape { ... }
```

Permitted subtypes must be `final`, `sealed`, or `non-sealed`. Compiler enforces a closed set → enables exhaustive pattern matching in switch (no `default` needed).

---

## 12. Virtual Threads (Java 21 standard)

| | Platform Thread | Virtual Thread |
|---|---|---|
| Backing | OS thread | JVM-managed (M:N over carriers) |
| Cost | ~1 MB stack | KB |
| When blocking | OS thread blocked | Parks VT, frees carrier |
| Pooling | Yes | NO — create per task |
| Best for | CPU-bound | I/O-bound / blocking |

```java
Thread vt = Thread.ofVirtual().start(() -> doWork());
try (var ex = Executors.newVirtualThreadPerTaskExecutor()) {
    var futures = tasks.stream().map(ex::submit).toList();
}
```

In Spring Boot 3.2+: `spring.threads.virtual.enabled=true` → embedded server uses VTs for request handling.

---

## 13. Sequenced Collections (Java 21)

```java
LinkedList<String> list = new LinkedList<>(List.of("a","b","c"));
list.getFirst()    // "a"  — replaces get(0)
list.getLast()     // "c"
list.reversed()    // reversed view (no copy)

LinkedHashMap<String, Integer> map = ...;
map.firstEntry();
map.lastEntry();
map.reversed();
```

New interfaces unify first/last/reversed across List, Deque, SortedSet, LinkedHashMap.

---

Move to `02-qa.md` after reading.
