# 09 — Java Core: Concepts

## What This Topic Covers
- Collections framework (List, Set, Map)
- HashMap internals
- Concurrency basics (synchronized, volatile, atomics)
- Exception hierarchy
- equals/hashCode contract
- Comparable vs Comparator

Read time: ~30 min. Most of this you know — this is a refresher, not a deep dive.

---

## 1. Collections Hierarchy

```
Iterable
  └── Collection
        ├── List   (ordered, allows duplicates)
        ├── Set    (no duplicates)
        └── Queue  (FIFO/priority)
              └── Deque (double-ended)

Map (separate hierarchy)
  ├── HashMap
  ├── LinkedHashMap (insertion order)
  ├── TreeMap (sorted)
  └── ConcurrentHashMap (thread-safe)
```

### List Implementations

| | ArrayList | LinkedList |
|---|---|---|
| Backing | Resizable array | Doubly-linked list |
| `get(i)` | O(1) | O(n) |
| `add` (end) | O(1) amortized | O(1) |
| Insert/remove (middle) | O(n) | O(1) once at position |
| Memory | Compact | Each node has prev/next overhead |

**Default to ArrayList.** Use LinkedList only for queue-like access at both ends — and even then prefer `ArrayDeque`.

### Set Implementations

| | HashSet | LinkedHashSet | TreeSet |
|---|---|---|---|
| Order | None | Insertion | Sorted |
| Backing | HashMap | LinkedHashMap | TreeMap (Red-Black tree) |
| add/contains/remove | O(1) | O(1) | O(log n) |
| Null | One allowed | One allowed | No null (NPE) |

### Map Implementations

| | HashMap | LinkedHashMap | TreeMap | ConcurrentHashMap |
|---|---|---|---|---|
| Order | None | Insertion (or access) | Sorted by key | None |
| put/get | O(1) | O(1) | O(log n) | O(1) |
| Thread-safe | No | No | No | **Yes** |

---

## 2. HashMap Internals

1. Backed by an array of `Node<K,V>` (default capacity 16, load factor 0.75).
2. `put(k, v)`: compute `hash(k.hashCode())`, then `index = hash & (capacity - 1)`.
3. Same key (`equals`)? Replace value. Different key? Collision → linked list.
4. **Java 8+**: when a bucket has > 8 entries → linked list converts to **Red-Black tree** (O(log n) lookup instead of O(n)).
5. When `size > capacity * loadFactor`: **rehash** — capacity doubles, all entries redistributed.

### Why 0.75?
Balance between memory waste (low LF = many empty slots) and collisions (high LF = many collisions). 0.75 is empirically tuned.

### HashMap is NOT thread-safe
Concurrent `put` can corrupt the linked list (Java 7) or just lose updates. Use `ConcurrentHashMap` for multi-threaded access.

---

## 3. Concurrency Essentials

### `synchronized`
Acquires intrinsic monitor lock. Provides BOTH visibility and atomicity.
```java
public synchronized void increment() { count++; }       // locks `this`
public static synchronized void m() { ... }             // locks `Class<?>`
synchronized (lock) { ... }                             // locks `lock` object
```

### `volatile`
**Visibility only**, no atomicity. Each read sees the latest write.
```java
private volatile boolean stop = false;     // perfect for shutdown flags
private volatile int count;
count++;                                    // BROKEN — read-modify-write not atomic
```

### Atomic variables
Lock-free atomic operations via CAS (Compare-And-Swap):
```java
AtomicInteger counter = new AtomicInteger(0);
counter.incrementAndGet();        // atomic
counter.compareAndSet(0, 100);    // atomic
LongAdder hotCounter = new LongAdder();   // even faster under high contention
```

### ExecutorService factory methods
```java
Executors.newFixedThreadPool(n)
Executors.newCachedThreadPool()
Executors.newSingleThreadExecutor()
Executors.newScheduledThreadPool(n)
Executors.newVirtualThreadPerTaskExecutor()    // Java 21
```

### Synchronizers
- **CountDownLatch**: one-time gate. N `countDown()`s release `await()`.
- **CyclicBarrier**: N threads `await()`; once all arrive, all proceed; reusable.
- **Semaphore**: permit pool — limits concurrent access.
- **ReentrantLock**: like `synchronized` but with `tryLock(timeout)`, fairness option, multiple `Condition`s.

---

## 4. Exception Hierarchy

```
Throwable
├── Error              (unrecoverable: OutOfMemoryError, StackOverflowError)
└── Exception
    ├── RuntimeException   (unchecked: NPE, IllegalArgumentException)
    └── (other checked: IOException, SQLException)
```

**Checked**: compiler forces handling (`throws` or `try-catch`). For recoverable problems.
**Unchecked**: not enforced. For programmer errors.

Modern preference: unchecked for service code (Spring/JPA exceptions are unchecked); checked only at narrow library boundaries.

---

## 5. equals/hashCode Contract

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Person p)) return false;     // Java 16+ pattern matching
    return age == p.age && Objects.equals(name, p.name);
}

@Override
public int hashCode() {
    return Objects.hash(name, age);
}
```

**Contract:**
1. Reflexive: `x.equals(x) == true`
2. Symmetric: `x.equals(y) == y.equals(x)`
3. Transitive: if `x.equals(y)` and `y.equals(z)`, then `x.equals(z)`
4. Consistent: repeated calls return the same
5. `x.equals(null) == false`
6. **`x.equals(y)` ⇒ `x.hashCode() == y.hashCode()`** (the converse need NOT hold)

`HashMap`/`HashSet` use `hashCode` to find the bucket and `equals` to confirm. Breaking this loses lookups silently.

---

## 6. Comparable vs Comparator

**Comparable**: natural ordering, defined in the class.
```java
class Person implements Comparable<Person> {
    public int compareTo(Person o) { return this.age - o.age; }
}
```

**Comparator**: external ordering, multiple alternatives possible.
```java
Comparator<Person> byName = Comparator.comparing(Person::getName);
Comparator<Person> byAge = Comparator.comparingInt(Person::getAge);
list.sort(byAge.thenComparing(byName).reversed());
```

Use Comparator when ordering depends on context.

---

## 7. Strings

- **Immutable** — security, thread-safety, hashCode caching, interning
- **String pool** — literals are interned; `"a" == "a"` is true
- **`new String("a")`** creates a new heap object (NOT pooled)
- **StringBuilder** for mutable string building (NOT thread-safe)
- **StringBuffer** is the synchronized variant (rarely needed)

---

Move on to `02-qa.md` after reading.
