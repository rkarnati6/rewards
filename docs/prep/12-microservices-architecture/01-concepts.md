# 12 — Microservices Architecture: Concepts

## What This Topic Covers
- Microservices vs monolith — when each
- Service discovery, API gateway, BFF
- Sync vs async communication
- Resilience patterns (recap)
- Distributed tracing
- Saga and Outbox (recap from design patterns)

Read time: ~25 min.

---

## 1. What Is a Microservice?

A small, independently deployable service with its own data store, communicating via lightweight protocols (HTTP/messaging). Replaces the monolith pattern (one big app).

### Microservice characteristics
- **Single bounded context** — owns one slice of the domain
- **Independent deployment** — its own CI/CD pipeline
- **Owned data** — its own database, no shared schemas
- **Polyglot capable** — services can use different languages/stacks
- **Communicates via APIs** — typically HTTP/REST or async messaging

---

## 2. Microservices vs Monolith — When Each

### Monolith first?
For a new product with <10 engineers and unclear domain boundaries — **start monolithic**. Modular monolith is even better — internal modules with strict boundaries, single deployable. Later, extract microservices when boundaries are proven.

### When microservices are right
- **Multiple teams** need independent deployment cadence
- Services have very different **scaling needs** (checkout vs user-profile)
- **Tech diversity** matters (Java for transactions, Python for ML)
- **Fault isolation** matters (payment outage shouldn't kill product browsing)
- Operations is mature: CI/CD, observability, on-call established

### When microservices hurt
- Small team — coordination overhead exceeds gains
- Unclear boundaries — you'll be refactoring service boundaries painfully
- Operations isn't ready — distributed systems amplify operational gaps

At Evernorth: 30+ microservices, but the boundaries were settled over years.

---

## 3. Synchronous vs Asynchronous Communication

### Synchronous (REST/gRPC)
- **Pros**: simple, easy to reason about
- **Cons**: temporal coupling — caller waits; downstream failure cascades

### Asynchronous (Kafka/RabbitMQ/SQS)
- **Pros**: decouples in time; better fault isolation; can replay events; scales elastically
- **Cons**: requires eventual-consistency thinking; harder to debug; ordering complications

### Typical pattern
- Sync REST for **queries** (latency-sensitive, immediate)
- Async events for **state changes / notifications** (decouple producers from consumers)

---

## 4. Service Discovery

Microservices don't have fixed IPs — pods/instances come and go.

### Options
- **Eureka** (Netflix): client-side service discovery; clients query Eureka and pick instances
- **Consul** (HashiCorp): server-side; richer health checks, KV store
- **K8s DNS** (built-in): service-name.namespace.svc.cluster.local — most cloud-native shops use this

In OpenShift/Kubernetes, you typically rely on cluster DNS — `http://payment-service:8080` resolves to the current pods.

---

## 5. API Gateway

Single entry point in front of many microservices. Responsibilities:
- **Routing** — `/api/customers/*` → customer-service
- **Authentication** — validate JWT once at the edge
- **Rate limiting**
- **Request/response transformation**
- **Response aggregation** (combining multiple downstream calls)

Tools: **Spring Cloud Gateway**, Kong, AWS API Gateway, Istio Gateway.

Without a gateway: every client must know every service URL and do auth itself.

---

## 6. Backend for Frontend (BFF)

A specialized API gateway/aggregator per client type — `mobile-bff`, `web-bff`, `partner-bff`. Each composes calls to multiple downstream services and shapes the response for that client.

Avoids over-fetching on mobile, simplifies client code, lets each client team own their BFF.

---

## 7. Resilience (Recap from Topic 5)

Critical patterns:
- **Circuit Breaker**: open after failure threshold, fail fast
- **Retry**: transient failure recovery with exponential backoff
- **Bulkhead**: thread isolation per dependency
- **Time Limiter**: bounded wait
- **Fallback**: degraded response when downstream fails

These prevent cascading failures across the microservice mesh.

---

## 8. Distributed Tracing

Each request gets a `traceId` propagated across all service hops (HTTP headers like `traceparent` per W3C spec). Each operation in a service is a `span` with start/end times, parent span ID, tags.

Tools:
- **Spring Cloud Sleuth** (deprecated since Spring Boot 3) — auto-instrumentation
- **Micrometer Tracing** — replacement, integrates with OpenTelemetry
- **OpenTelemetry** — vendor-neutral standard
- **Jaeger / Zipkin** — trace visualization
- **Dynatrace, Datadog** — commercial APM that auto-instruments

Critical for debugging multi-hop latencies. At Evernorth, Dynatrace gave you PurePath traces across the 30+ services automatically.

---

## 9. Logging in Microservices

### Structured logging (always)
JSON output with named fields:
```json
{"timestamp":"2026-05-07T...", "level":"INFO", "traceId":"abc","msg":"order placed","orderId":42}
```

### MDC (Mapped Diagnostic Context)
Per-thread context attached to every log line. Set traceId in a filter; every log line in that request includes it.

```java
MDC.put("traceId", traceId);
try {
    // ... process ...
} finally {
    MDC.clear();
}
```

### Centralized aggregation
Splunk, ELK, Loki — all logs flow to one searchable system. Without this, debugging across 30 services is impossible.

---

## 10. Saga & Outbox (Recap from Design Patterns)

### Saga
Distributed transaction without 2PC. Each service does its part; on failure, compensating actions roll back.

### Outbox Pattern
Solves the dual-write problem. Write business data + event row to outbox table in same DB transaction; separate poller publishes to Kafka.

Both critical for **event-driven microservices**.

---

## 11. Architectural Trade-offs

When asked "why microservices?", a senior answer says **"it depends"** and lists trade-offs:

| Benefit | Cost |
|---|---|
| Independent deployment | More CI/CD pipelines to maintain |
| Independent scaling | More operational complexity |
| Tech diversity | Cognitive overhead |
| Fault isolation | Network failure modes |
| Team autonomy | Coordination overhead for cross-cutting concerns |
| | Distributed transactions are hard |
| | Debugging across services |

---

## 12. Tying Back to Your Daily Work at Evernorth

You wrote: "30+ microservices on the Customer Support Portal."

Be ready for:
- "Why microservices?" → 4 portal teams, independent deployment cadence, services scale differently, fault isolation
- "How do you handle inter-service communication?" → REST for queries, Kafka for events
- "How do you trace a slow request?" → Dynatrace PurePath traces with traceId from logs in Splunk
- "How do you handle a downstream failure?" → Resilience4j circuit breaker + bulkhead + fallback

---

Move to `02-qa.md`.
