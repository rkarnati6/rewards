# 06 — Hazelcast Caching: Concepts

## What This Topic Covers
- Why caching, why distributed caching
- Hazelcast as an in-memory data grid (IMDG)
- Hazelcast vs Redis vs EhCache vs Caffeine
- Partitioning and replication
- Near-cache
- Eviction and TTL
- Cache stampede prevention
- Spring Cache integration

Read time: ~30 min.

---

## 1. Why Caching?

Two reasons:
1. **Speed** — RAM is ~100,000x faster than DB.
2. **Load** — every cache hit is a DB query NOT made.

Caches save money (smaller DBs), reduce latency (microseconds vs milliseconds), and absorb traffic spikes.

But caches add complexity:
- Stale data (cache vs DB diverge)
- Cache invalidation (the "two hardest problems in CS")
- Cache stampede (everything misses at once)
- Memory pressure (cache fills RAM)

**Distributed caching** = the cache is shared across multiple application nodes/pods. So a value cached on Pod A is visible to Pod B.

---

## 2. The Cache Spectrum

| Cache | Where it runs | Scope | Latency | Use case |
|---|---|---|---|---|
| **Caffeine** | In-process (your JVM) | Per-pod | Sub-microsecond | Hot read-mostly data, per-instance |
| **EhCache** | In-process | Per-pod (or distributed via Terracotta) | Sub-microsecond | Same as Caffeine; older Java tradition |
| **Hazelcast** | Embedded peer-to-peer cluster of JVMs | Cluster-wide | ~ms (with near-cache, sub-ms hit) | Distributed cache shared across pods |
| **Redis** | External server (separate process) | Cluster-wide | ~ms | Distributed cache, sessions, distributed locks |

### Key trade-offs

**In-process** (Caffeine, EhCache):
- ✅ Fastest possible (no network)
- ❌ Each pod has its own copy → eviction inconsistency
- ❌ Cache is lost when pod restarts

**Distributed external** (Redis):
- ✅ Single source of truth across pods
- ❌ Network hop on every access
- ❌ Separate operational burden (manage Redis cluster)

**Distributed embedded** (Hazelcast):
- ✅ Shared cluster state with peer-to-peer JVMs (no separate server)
- ✅ Near-cache gives in-process speed for hot keys + cluster consistency
- ✅ Pod failures redistribute partitions automatically
- ❌ Adds memory to each app pod
- ❌ Requires careful network/multicast or TCP/IP cluster discovery

---

## 3. Hazelcast — How It Actually Works

Hazelcast embeds a clustered runtime in each JVM. JVMs discover each other and form a peer-to-peer **cluster**. Data structures (Map, Queue, Topic, Lock, etc.) are distributed across all members.

```
Pod 1 (JVM)              Pod 2 (JVM)              Pod 3 (JVM)
┌──────────────┐         ┌──────────────┐         ┌──────────────┐
│ Hazelcast    │◄───────►│ Hazelcast    │◄───────►│ Hazelcast    │
│ Member       │         │ Member       │         │ Member       │
│              │         │              │         │              │
│ Partitions:  │         │ Partitions:  │         │ Partitions:  │
│ 0-90 (P)     │         │ 91-180 (P)   │         │ 181-270 (P)  │
│ 181-270 (B)  │         │ 0-90 (B)     │         │ 91-180 (B)   │
└──────────────┘         └──────────────┘         └──────────────┘

P = Primary owner;  B = Backup
```

### Partitions
Hazelcast splits data into **271 partitions** (default) by default. Each partition has a **primary owner** member and zero or more **backups** on other members. The partition assignment is determined by hashing the key.

When a member joins: partitions rebalance.
When a member leaves: backups become primaries; new backups are created.

### Replicas (backups)
Each partition can have N backup copies on other members:
```yaml
hazelcast:
  map:
    customers:
      backup-count: 1
      async-backup-count: 0   # asynchronous backups
```
- `backup-count: 1` (default) = 1 synchronous backup (write goes to primary AND backup before returning)
- More backups = more durability, more memory cost

If a member dies: backups are promoted instantly. No data loss.

---

## 4. Near-Cache — The Killer Feature

A near-cache is a **local copy of a subset of distributed cache entries**, kept in each member's local memory.

```
Read flow (with near-cache):
   Pod 1 reads "customer-42" → local near-cache → MISS
                            → cluster → "customer-42" → fetch from primary owner
                            → store in local near-cache
                            → return

   Pod 1 reads "customer-42" again → near-cache HIT → return immediately
   Pod 1 reads "customer-43" again → near-cache HIT → return immediately

   Pod 2 reads "customer-42" → its own near-cache → MISS first time, hit after
```

First read is a network hop. Subsequent reads on the same pod are sub-microsecond.

```yaml
hazelcast:
  map:
    customers:
      near-cache:
        max-size: 10000
        time-to-live-seconds: 60
        invalidate-on-change: true        # auto-invalidate on cluster updates
```

### The trade-off
Near-cache trades **stronger consistency** for **dramatic speed**. With `invalidate-on-change: true`, when a value updates, the cluster broadcasts an invalidation to all members' near-caches. Brief inconsistency window (milliseconds) — acceptable for most read paths.

For data that MUST be consistent, skip near-cache and accept the network hop on every read.

---

## 5. Eviction and TTL

Two mechanisms to bound cache size:

### TTL (time-to-live)
Entries expire after a duration:
```yaml
time-to-live-seconds: 3600    # 1 hour
```
Distinct from `max-idle-seconds`, which expires entries after no access (rather than after creation).

### Eviction Policy
When cache reaches `max-size`, Hazelcast removes entries by policy:
- **LRU** (Least Recently Used) — common default
- **LFU** (Least Frequently Used) — better for skewed access patterns
- **NONE** — no eviction (entries removed only by TTL)
- **RANDOM** — rare

```yaml
hazelcast:
  map:
    customers:
      max-size:
        policy: PER_NODE        # or USED_HEAP_SIZE, USED_HEAP_PERCENTAGE
        size: 100000
      eviction-policy: LRU
```

---

## 6. Spring Cache Integration

Spring's `@Cacheable` abstracts the cache provider — the same code works with Hazelcast, Redis, Caffeine, etc.

### Setup
```xml
<dependency>
    <groupId>com.hazelcast</groupId>
    <artifactId>hazelcast-spring</artifactId>
</dependency>
```

```java
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public HazelcastInstance hazelcastInstance() {
        Config config = new Config();
        config.setInstanceName("evernorth-csp");
        // configure maps, network, etc.
        return Hazelcast.newHazelcastInstance(config);
    }

    @Bean
    public CacheManager cacheManager(HazelcastInstance hz) {
        return new HazelcastCacheManager(hz);
    }
}
```

### Usage
```java
@Service
public class CustomerService {

    @Cacheable(value = "customers", key = "#id")
    public Customer findById(String id) {
        return customerRepository.findById(id).orElseThrow();
        // first call: hits DB, stores in cache
        // subsequent calls: returns from cache without method execution
    }

    @CachePut(value = "customers", key = "#customer.id")
    public Customer update(Customer customer) {
        return customerRepository.save(customer);
        // ALWAYS executes; cache is updated with the result
    }

    @CacheEvict(value = "customers", key = "#id")
    public void delete(String id) {
        customerRepository.deleteById(id);
        // removes the entry from cache
    }

    @CacheEvict(value = "customers", allEntries = true)
    public void clearAll() { ... }
}
```

### Same proxy gotcha as `@Transactional`
- Self-invocation bypasses caching (proxy not involved)
- Methods must be `public`
- Caller must be a different bean (or self-injected)

---

## 7. Cache Stampede Prevention

A cache stampede happens when many requests miss the cache simultaneously, all hitting the DB:
- Cache TTL expires for a hot key
- 1000 concurrent requests all see a miss
- 1000 concurrent DB queries fire
- DB melts down

### Three mitigation patterns

**1. `@Cacheable(sync=true)`** — Spring Cache's lock-on-miss:
```java
@Cacheable(value = "customers", key = "#id", sync = true)
public Customer findById(String id) { ... }
```
Only ONE thread loads on miss; others wait for the result.

**2. Application-level lock-on-miss** — implement manually with Hazelcast `IMap.lock(key)`.

**3. Probabilistic early refresh** — refresh entries slightly before TTL expiry (e.g., at 80% of TTL) so cold misses are rare.

---

## 8. Distributed Locks with Hazelcast

```java
IMap<String, Customer> customerMap = hazelcast.getMap("customers");
customerMap.lock("customer-42");
try {
    // exclusive access cluster-wide for this key
    Customer c = customerMap.get("customer-42");
    c.incrementCounter();
    customerMap.put("customer-42", c);
} finally {
    customerMap.unlock("customer-42");
}
```

Use case: "ensure only one node processes this customer's update". Released via `unlock()` or automatically on partition migration.

**Caveat**: locks are NOT durable across cluster restart. Don't rely on them for transactional integrity.

---

## 9. Hazelcast vs Redis — When Each?

| | Hazelcast | Redis |
|---|---|---|
| Architecture | Embedded peer-to-peer | External server |
| Operational burden | Minimal (just app pods) | Manage Redis cluster |
| Network hop | None (with near-cache) | Always |
| Memory | Adds to each app pod | Separate Redis pods |
| Data structures | Map, Queue, Topic, Lock, MultiMap, Set, IList | Strings, Lists, Sets, Hashes, Streams, Pub/Sub |
| Persistence | Limited (Hot Restart, Cluster Quorum) | RDB snapshots, AOF logs |
| Mature ops tools | Hazelcast Management Center | Many (Redisson, RedisInsight) |

**Pick Hazelcast when**: you want a JVM-embedded cluster, near-cache speed, no separate Redis cluster.
**Pick Redis when**: you need cross-language access, advanced data structures, or your team already runs Redis at scale.

---

## 10. Tying Back to Your Daily Work at Evernorth

You said: "We use Hazelcast for distributed caching."

If asked: "Walk me through how you used Hazelcast in production":
> "On the Customer Support Portal we have 30+ microservices, each with multiple pod replicas in OpenShift. We used Hazelcast to cache customer profile lookups — these are read 100x more than written. With near-cache configured on the customer-profiles map, the first read on a pod fetches from the cluster and caches locally; subsequent reads on the same pod are sub-microsecond. We set TTL to 5 minutes and `invalidate-on-change: true`, so when the profile service updates a customer, all near-caches are invalidated within milliseconds. This dropped our dashboard P95 latency significantly while keeping the data consistent enough for support agents."

---

## 11. Test Your Understanding

1. What's a distributed cache and why use one?
2. Hazelcast vs Redis — when each?
3. What's a near-cache? What's the trade-off?
4. What's a partition vs a replica/backup?
5. Three ways to mitigate cache stampede.
6. What's `@Cacheable(sync=true)` and what problem does it solve?
7. What's the same proxy gotcha that `@Cacheable` shares with `@Transactional`?

If yes → ready for Q&A.

---

## Next

Drill `02-qa.md`. Then move to topic 7 (Databases & SQL).
