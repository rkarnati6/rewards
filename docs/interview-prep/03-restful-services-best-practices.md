# RESTful Services — Modern Standards & Spring Boot Implementation

A practical, opinionated guide to designing and building production-grade REST APIs in 2026. Covers the architectural constraints, the URL/verb/status conventions, the headers and content negotiation, the error model (RFC 7807), documentation (OpenAPI), security, observability, versioning, and testing — with concrete Spring Boot code for each.

---

## Table of contents

1. [What "REST" actually means (Fielding's constraints)](#1-what-rest-actually-means-fieldings-constraints)
2. [Resource modeling: URLs, verbs, status codes](#2-resource-modeling-urls-verbs-status-codes)
3. [Request/response design](#3-requestresponse-design)
4. [Errors: RFC 7807 ProblemDetail](#4-errors-rfc-7807-problemdetail)
5. [Validation](#5-validation)
6. [Pagination, sorting, filtering](#6-pagination-sorting-filtering)
7. [Caching: ETag, Cache-Control, conditional requests](#7-caching-etag-cache-control-conditional-requests)
8. [Versioning](#8-versioning)
9. [HATEOAS (when and why)](#9-hateoas-when-and-why)
10. [Idempotency for unsafe verbs](#10-idempotency-for-unsafe-verbs)
11. [Concurrency: optimistic locking, If-Match](#11-concurrency-optimistic-locking-if-match)
12. [Bulk and partial updates](#12-bulk-and-partial-updates)
13. [Content negotiation and compression](#13-content-negotiation-and-compression)
14. [CORS](#14-cors)
15. [Security: OAuth2 / JWT, TLS, headers](#15-security-oauth2--jwt-tls-headers)
16. [Rate limiting and quotas](#16-rate-limiting-and-quotas)
17. [Observability: logging, metrics, tracing](#17-observability-logging-metrics-tracing)
18. [API documentation: OpenAPI 3.1 / Swagger](#18-api-documentation-openapi-31--swagger)
19. [Async, long-running, and streaming endpoints](#19-async-long-running-and-streaming-endpoints)
20. [Testing strategy](#20-testing-strategy)
21. [Production checklist](#21-production-checklist)
22. [Anti-patterns](#22-anti-patterns)

---

## 1. What "REST" actually means (Fielding's constraints)

REST is an *architectural style*, not a protocol. Roy Fielding's 2000 dissertation lists six constraints; you should be able to name them:

1. **Client-server** — separation of concerns.
2. **Stateless** — no server-side session per request; each request carries everything needed to process it.
3. **Cacheable** — responses are explicitly marked cacheable or not.
4. **Uniform interface** — resources, representations, self-descriptive messages, HATEOAS.
5. **Layered system** — proxies, gateways, load balancers must be transparent.
6. **Code-on-demand** (optional, rarely used).

In practice, modern HTTP APIs satisfy 1–5 to varying degrees. Most "REST APIs" you build are really **resource-oriented HTTP+JSON APIs** — pragmatic, stateless, JSON-based, but rarely fully HATEOAS. That's fine; just be precise about the term.

---

## 2. Resource modeling: URLs, verbs, status codes

### URLs are nouns. Verbs go in the HTTP method.

```
✓ GET    /api/customers/1/transactions
✓ POST   /api/customers/1/transactions
✗ POST   /api/getCustomerTransactions          ← verb in URL
✗ POST   /api/customers/1/transactions/create  ← redundant
```

**Conventions:**
- **Plural nouns**: `/customers`, `/transactions`. Pick one rule and stay consistent.
- **Hierarchy expresses ownership**: `/customers/{id}/transactions`.
- **Kebab-case** for multi-word path segments: `/email-templates`, not `/email_templates` or `/emailTemplates`.
- **Lowercase**, no trailing slash.
- **Query parameters** for filters and pagination, not for identity: `?status=PAID&from=2026-01-01`.

### HTTP verb semantics

| Verb | Idempotent | Safe | Body | Use for |
|---|---|---|---|---|
| `GET` | ✓ | ✓ | no | Read a resource |
| `HEAD` | ✓ | ✓ | no | Headers only |
| `OPTIONS` | ✓ | ✓ | no | CORS preflight, capabilities |
| `POST` | ✗ | ✗ | yes | Create, or non-idempotent commands |
| `PUT` | ✓ | ✗ | yes | Replace the entire resource |
| `PATCH` | ✗ usually | ✗ | yes | Partial update (JSON Patch / Merge Patch) |
| `DELETE` | ✓ | ✗ | optional | Remove |

**Idempotent** = repeating the request has the same effect as one call. **Safe** = no server-side state change. Clients (and proxies) rely on these semantics — for example, an HTTP load balancer may automatically retry idempotent methods.

### Status codes you actually use

| Code | Meaning | When |
|---|---|---|
| **200** OK | Success with body | Successful `GET`/`PUT`/`PATCH` |
| **201** Created | New resource | `POST` that creates; include `Location` header |
| **202** Accepted | Async accepted | Long-running task started |
| **204** No Content | Success, no body | `DELETE`, or `PUT`/`PATCH` with no echo |
| **301/302/307/308** | Redirect | 308 preserves method/body; prefer over 301 for permanent |
| **304** Not Modified | Conditional GET hit cache | Used with `ETag`/`If-None-Match` |
| **400** Bad Request | Malformed/invalid input | Validation failure |
| **401** Unauthorized | No / bad credentials | Always include `WWW-Authenticate` |
| **403** Forbidden | Authenticated but not allowed | RBAC denial |
| **404** Not Found | Resource doesn't exist | |
| **405** Method Not Allowed | Verb not supported on URL | Include `Allow` header |
| **406** Not Acceptable | Cannot serve requested `Accept` type | |
| **409** Conflict | State conflict | Optimistic-lock failure, duplicate-create |
| **410** Gone | Permanently removed | Use sparingly |
| **412** Precondition Failed | `If-Match` mismatch | Concurrency conflict |
| **415** Unsupported Media Type | Bad `Content-Type` | |
| **422** Unprocessable Entity | Syntactically valid, semantically wrong | Validation, business rule |
| **429** Too Many Requests | Rate-limited | Include `Retry-After` |
| **500** Internal Server Error | Unhandled bug | Hide details |
| **502/503/504** | Upstream / overloaded / timeout | Gateway responses |

**400 vs 422** — debated for years. Modern guidance: use 400 for malformed JSON / type errors, 422 for business-validation failures. Be consistent within an API.

### Spring Boot examples

```java
@PostMapping("/customers")
public ResponseEntity<CustomerResponse> create(
        @Valid @RequestBody CreateCustomerRequest req,
        UriComponentsBuilder uri) {
    Customer saved = service.create(req);
    URI location = uri.path("/api/customers/{id}").buildAndExpand(saved.getId()).toUri();
    return ResponseEntity.created(location).body(CustomerResponse.from(saved));
}

@GetMapping("/customers/{id}")
public CustomerResponse get(@PathVariable Long id) {
    return CustomerResponse.from(service.findById(id));
}

@PutMapping("/customers/{id}")
public CustomerResponse replace(@PathVariable Long id,
                                @Valid @RequestBody CustomerRequest req) {
    return CustomerResponse.from(service.replace(id, req));
}

@DeleteMapping("/customers/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void delete(@PathVariable Long id) {
    service.delete(id);
}
```

Notes:
- `ResponseEntity.created(location)` sets status 201 and the `Location` header in one line.
- `@ResponseStatus(HttpStatus.NO_CONTENT)` lets you return 204 with no body.
- Returning `CustomerResponse` directly (no `ResponseEntity`) is fine when you just need 200; let Spring do the work.

---

## 3. Request/response design

### Body shape — DTO, not entity

Never serialize JPA entities. Define request and response DTOs. With Java 21:

```java
public record CreateTransactionRequest(
    @NotNull Long customerId,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotNull @PastOrPresent LocalDate date) {}

public record TransactionResponse(
    Long id, Long customerId, BigDecimal amount, LocalDate date, int points) {}
```

### Field naming

- **camelCase JSON** — `customerId`, `monthlyRewards`. Jackson defaults to this; many APIs converge here for cross-language ergonomics.
- Snake-case (`customer_id`) is fine too — be consistent.
- Avoid abbreviations: `transactionId` not `txnId`.

### Dates and times

- **ISO 8601** strings: `2026-01-15` for `LocalDate`, `2026-01-15T18:30:00Z` for `Instant`.
- Always emit times in UTC; let clients localize.
- In Java, prefer `java.time` (`Instant`, `OffsetDateTime`, `LocalDate`). Never `java.util.Date`.

### Money

- Strings, not floats: `"amount": "120.99"`. Floats lose precision in JSON.
- Always include the currency: `"amount": "120.99", "currency": "USD"`.
- Server-side: `BigDecimal`, never `double`.

### Lists

Always wrap collections in an envelope so you have a place to add metadata later:

```json
{
  "data": [ ... ],
  "page": { "number": 0, "size": 20, "totalElements": 137, "totalPages": 7 }
}
```

A bare top-level array (`[ {...}, {...} ]`) makes future evolution painful.

### Booleans and enums

- Booleans named affirmatively: `enabled` not `disabled`.
- Enums as strings (`"PAID"`, `"PENDING"`), not numeric ordinals — ordinals reorder when someone adds a value.

---

## 4. Errors: RFC 7807 ProblemDetail

The modern error format. Standardized in **RFC 9457** (which obsoletes the original RFC 7807, but is largely compatible). One JSON object describes the problem:

```json
{
  "type": "https://errors.example.com/customer-not-found",
  "title": "Customer not found",
  "status": 404,
  "detail": "Customer with id 99 does not exist.",
  "instance": "/api/customers/99",
  "traceId": "0e8b9f2d4c4e45a09c4b...",
  "errors": [ { "field": "amount", "msg": "must be positive" } ]
}
```

Spring 6 / Boot 3 ships `org.springframework.http.ProblemDetail` as a first-class type:

```java
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleNotFound(CustomerNotFoundException ex,
                                        HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setType(URI.create("https://errors.example.com/customer-not-found"));
        pd.setTitle("Customer not found");
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("traceId", MDC.get("traceId"));
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> Map.of("field", fe.getField(), "msg", fe.getDefaultMessage()))
            .toList());
        return pd;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraint(ConstraintViolationException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setProperty("errors", ex.getConstraintViolations().stream()
            .map(v -> Map.of("path", v.getPropertyPath().toString(), "msg", v.getMessage()))
            .toList());
        return pd;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled error", ex);
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }
}
```

**Rules:**
- One `@RestControllerAdvice`, many `@ExceptionHandler` methods.
- The `type` URI doesn't have to dereference; it's an opaque identifier.
- Never leak stack traces in production. Log them server-side, return a `traceId` so support can correlate.

---

## 5. Validation

`spring-boot-starter-validation` brings Hibernate Validator (Jakarta Bean Validation 3.0).

```java
public record CreateCustomerRequest(
    @NotBlank @Size(min = 2, max = 100) String name,
    @Email String email,
    @Pattern(regexp = "\\+?[0-9 -]{7,15}") String phone,
    @NotNull @DecimalMin("0.00") BigDecimal creditLimit) {}
```

```java
@PostMapping
public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest req) { ... }

// validate URL path/query parameters too:
@RestController
@Validated   // <- needed for parameter-level constraints
public class CustomerController {
    @GetMapping("/customers")
    public List<CustomerResponse> list(@RequestParam @Min(1) @Max(100) int size) { ... }
}
```

### Custom validator

```java
@Constraint(validatedBy = AmountValidator.class)
@Target({FIELD, PARAMETER}) @Retention(RUNTIME)
public @interface ValidAmount {
    String message() default "invalid amount";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class AmountValidator implements ConstraintValidator<ValidAmount, BigDecimal> {
    public boolean isValid(BigDecimal value, ConstraintValidatorContext ctx) {
        return value != null && value.signum() > 0 && value.scale() <= 2;
    }
}
```

---

## 6. Pagination, sorting, filtering

### Standard query-param shape

```
GET /api/transactions?page=0&size=20&sort=date,desc&customerId=42&from=2026-01-01
```

Spring Data exposes this directly:

```java
@GetMapping("/transactions")
public Page<TransactionResponse> list(@RequestParam Long customerId,
                                      @RequestParam(required = false) LocalDate from,
                                      Pageable pageable) {                  // page,size,sort
    return repo.findByCustomerIdAndDateGreaterThanEqual(customerId,
            from == null ? LocalDate.MIN : from, pageable)
        .map(TransactionResponse::from);
}
```

The default `Page` JSON wraps content + paging metadata:

```json
{ "content": [...], "totalElements": 137, "totalPages": 7, "number": 0, "size": 20, ... }
```

### Cursor-based pagination

For very large datasets, prefer cursor pagination (next-page token) — page numbers grow expensive when the offset is huge.

```
GET /api/transactions?cursor=eyJ0PSIyMDI2LTAxLTAxIn0&size=20
```

Encode the cursor as opaque base64 of `{ lastDate, lastId }` (a tuple is needed for stable ordering when timestamps tie).

### Filtering syntax

Three reasonable styles:

1. **Flat key=value**: `?status=PAID&minAmount=50` — simplest, easiest to validate.
2. **Operator suffix**: `?amount.gte=50&date.lt=2026-04-01` — flexible, parser-able.
3. **RSQL/FIQL**: `?filter=amount>=50;date<2026-04-01` — powerful, harder for clients.

Whichever you pick, define it in the OpenAPI spec.

---

## 7. Caching: ETag, Cache-Control, conditional requests

HTTP caching is mostly free if you set a couple of headers right.

### `Cache-Control`

```
Cache-Control: public, max-age=60, stale-while-revalidate=30
Cache-Control: no-store      ← sensitive data
Cache-Control: private       ← user-specific, browsers may cache, shared caches must not
```

### `ETag` and `If-None-Match` (conditional GET)

Server-generated opaque token; clients send it back to ask "is this still current?":

```http
# First request
GET /api/customers/1
200 OK
ETag: "v17"

# Subsequent
GET /api/customers/1
If-None-Match: "v17"

304 Not Modified           ← no body, saves bandwidth
```

Spring filter that handles this automatically:

```java
@Bean
ShallowEtagHeaderFilter shallowEtagHeaderFilter() {
    return new ShallowEtagHeaderFilter();
}
```

For *strong* ETags computed from version columns:

```java
@GetMapping("/customers/{id}")
public ResponseEntity<CustomerResponse> get(@PathVariable Long id) {
    Customer c = service.findById(id);
    return ResponseEntity.ok()
        .eTag("\"" + c.getVersion() + "\"")        // strong, opaque
        .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS))
        .body(CustomerResponse.from(c));
}
```

### `Last-Modified` / `If-Modified-Since`

Older alternative to ETag — same idea, less precise (1-second granularity). Use ETag.

---

## 8. Versioning

There are four common strategies; **URI versioning is the most pragmatic**:

1. **URI path**: `/api/v1/rewards`, `/api/v2/rewards`. Simple, very visible, easy to route. Drawback: technically violates the "URL identifies the resource" principle (the resource is the same; only the representation differs).
2. **Custom header**: `Accept-Version: 1`. Cleaner URLs but invisible in browsers and harder for caches.
3. **Media type**: `Accept: application/vnd.example.rewards.v1+json`. Theoretically purest. Rarely used in practice.
4. **Query parameter**: `/api/rewards?version=1`. Avoid; query params are for filtering, not identity.

**Versioning rules:**
- Bump major version only on *breaking* changes (removing fields, changing types, restructuring).
- Add fields freely on minor versions; clients should ignore unknown fields.
- Publish a deprecation policy: announce → 6+ months → remove.
- Set a `Deprecation: true` and `Sunset: <date>` response header on the deprecated version.

```java
@RestController
@RequestMapping("/api/v1/rewards")
public class RewardsControllerV1 { ... }
```

---

## 9. HATEOAS (when and why)

HATEOAS = the response includes links to the related actions you can perform next:

```json
{
  "id": 1,
  "name": "Alice",
  "_links": {
    "self":         { "href": "/api/customers/1" },
    "transactions": { "href": "/api/customers/1/transactions" },
    "rewards":      { "href": "/api/rewards/1" }
  }
}
```

`spring-hateoas` provides `EntityModel`, `CollectionModel`, and `linkTo(...)` helpers.

**Reality check**: most line-of-business APIs skip full HATEOAS. Use it when:
- Clients are long-lived and need to evolve independently.
- You're building a true "browseable" hypermedia API.
- You want to embed pagination links (`first`, `prev`, `next`, `last`) in collection responses — common compromise.

---

## 10. Idempotency for unsafe verbs

`POST` is non-idempotent by definition. To make `POST` retries safe, add an **idempotency key**:

```http
POST /api/payments
Idempotency-Key: 9b7c6e2a-...
```

Server-side, store `(idempotency-key, response)` in a short-lived table or cache. On a duplicate request with the same key, return the cached response without re-executing.

Spring sketch:

```java
@PostMapping("/payments")
public ResponseEntity<PaymentResponse> create(
        @RequestHeader("Idempotency-Key") UUID key,
        @Valid @RequestBody PaymentRequest req) {
    return idempotencyStore.findResponse(key)
        .map(r -> ResponseEntity.ok().body(r))
        .orElseGet(() -> {
            PaymentResponse resp = paymentService.create(req);
            idempotencyStore.save(key, resp);
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        });
}
```

Document it in the API spec; required headers should be discoverable.

---

## 11. Concurrency: optimistic locking, If-Match

Two clients, both editing a customer. Without protection, the last writer silently overwrites the first. Solution: **optimistic locking with a version**.

```java
@Entity
public class Customer {
    @Id @GeneratedValue Long id;
    @Version int version;          // incremented automatically
    String name;
}
```

JPA throws `OptimisticLockException` if `UPDATE customers SET ... WHERE id = ? AND version = ?` updates 0 rows.

To wire this through HTTP, use the **`If-Match`** header carrying the resource's ETag/version:

```http
PUT /api/customers/1
If-Match: "v17"
Content-Type: application/json

{ "name": "Alice J." }
```

```java
@PutMapping("/customers/{id}")
public ResponseEntity<CustomerResponse> update(
        @PathVariable Long id,
        @RequestHeader("If-Match") String ifMatch,
        @Valid @RequestBody CustomerRequest req) {
    int expectedVersion = parseEtag(ifMatch);
    Customer updated = service.update(id, expectedVersion, req);
    return ResponseEntity.ok()
        .eTag("\"" + updated.getVersion() + "\"")
        .body(CustomerResponse.from(updated));
}
```

If the version doesn't match, throw `OptimisticLockingFailureException`, mapped to `412 Precondition Failed`.

---

## 12. Bulk and partial updates

### Partial — JSON Patch (RFC 6902)

```http
PATCH /api/customers/1
Content-Type: application/json-patch+json

[
  { "op": "replace", "path": "/name", "value": "Alice J." },
  { "op": "remove",  "path": "/middleName" }
]
```

Implement with `com.github.fge:json-patch` or `com.github.java-json-tools:json-patch`.

### Partial — JSON Merge Patch (RFC 7396)

```http
PATCH /api/customers/1
Content-Type: application/merge-patch+json

{ "name": "Alice J.", "middleName": null }
```

Easier for clients; you read the partial DTO, then merge non-null fields onto the entity.

### Bulk

Two reasonable shapes:

1. **One request, an array body, all-or-nothing transaction.**
2. **One request, an array body, per-item status echo.** Better for partial failure:

```json
{
  "results": [
    { "id": 1, "status": "ok" },
    { "id": 2, "status": "error", "detail": "duplicate" }
  ]
}
```

Cap the array size (e.g., 1000) and document the limit.

---

## 13. Content negotiation and compression

Clients send `Accept`, server picks a representation:

```
Accept: application/json          ← default
Accept: application/xml           ← if you also produce XML
Accept: text/csv
```

Spring chooses the right `HttpMessageConverter` automatically. To advertise multiple types:

```java
@GetMapping(value = "/customers/{id}",
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
public CustomerResponse get(@PathVariable Long id) { ... }
```

Compression — gzip/Brotli — is set per server or per response:

```yaml
server:
  compression:
    enabled: true
    mime-types: application/json, application/xml
    min-response-size: 1024
```

Cuts JSON payload sizes ~80%; trivial to enable.

---

## 14. CORS

Browsers enforce same-origin by default; APIs called from different origins need `Access-Control-Allow-*` response headers.

Spring config:

```java
@Configuration
public class CorsConfig {
    @Bean
    WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override public void addCorsMappings(CorsRegistry r) {
                r.addMapping("/api/**")
                 .allowedOrigins("https://app.example.com")
                 .allowedMethods("GET","POST","PUT","PATCH","DELETE")
                 .allowedHeaders("*")
                 .exposedHeaders("ETag", "Location")
                 .allowCredentials(true)
                 .maxAge(3600);
            }
        };
    }
}
```

When using Spring Security, configure CORS *via the security chain* (`http.cors(...)`).

---

## 15. Security: OAuth2 / JWT, TLS, headers

### Default to OAuth2 + JWT for APIs

```java
@Configuration @EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http
            .csrf(c -> c.disable())                              // stateless
            .sessionManagement(s -> s.sessionCreationPolicy(STATELESS))
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(a -> a
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
            .build();
    }
}
```

`application.yml`:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://auth.example.com/realms/main
```

Spring Boot fetches the JWKS automatically and validates issuer, audience, signature, and expiry.

Method-level RBAC:

```java
@PreAuthorize("hasAuthority('SCOPE_rewards:read')")
public RewardsResponse get(...) { ... }

@PreAuthorize("#userId == authentication.principal.subject")
public ProfileResponse profile(@PathVariable Long userId) { ... }
```

### Always-on rules

- **TLS everywhere.** No plain HTTP, even internally where you can avoid it.
- **HSTS**: `Strict-Transport-Security: max-age=31536000; includeSubDomains; preload`.
- **Security headers**: `X-Content-Type-Options: nosniff`, `Referrer-Policy: no-referrer`, `Content-Security-Policy` (browser-facing apps).
- **CSRF**: required for cookie-based browser apps; disabled for stateless JWT-bearer APIs.
- **Don't log secrets/PII**: scrub `Authorization`, request bodies on auth endpoints, and PII fields.

---

## 16. Rate limiting and quotas

Two layers:

1. **Edge / gateway** — most rate limiting belongs at the API gateway (NGINX, AWS API Gateway, Cloudflare, Spring Cloud Gateway with Redis).
2. **Application** — per-user / per-tenant quotas live with business logic. Bucket4j is the standard JVM library.

Standard response when limited:

```http
HTTP/1.1 429 Too Many Requests
Retry-After: 30
RateLimit-Limit: 100
RateLimit-Remaining: 0
RateLimit-Reset: 30
```

(`RateLimit-*` headers are defined in IETF draft-ietf-httpapi-ratelimit-headers.)

---

## 17. Observability: logging, metrics, tracing

### Structured logging

JSON logs, one event per line, with a stable schema. Add `logstash-logback-encoder` or use Spring Boot's `logging.structured.format.console=ecs|gelf` (Boot 3.4+).

Always include a **trace-id / request-id**. The simplest pattern:

```java
public class RequestIdFilter extends OncePerRequestFilter {
    @Override protected void doFilterInternal(HttpServletRequest req,
                                              HttpServletResponse resp,
                                              FilterChain chain)
            throws IOException, ServletException {
        String id = Optional.ofNullable(req.getHeader("X-Request-Id"))
                            .orElse(UUID.randomUUID().toString());
        try (var ignored = MDC.putCloseable("requestId", id)) {
            resp.setHeader("X-Request-Id", id);
            chain.doFilter(req, resp);
        }
    }
}
```

### Metrics

Spring Boot Actuator + Micrometer give you JVM, HTTP, and JDBC metrics for free. Add custom ones:

```java
@Service
public class RewardsService {
    private final Counter calls;
    private final Timer timer;

    public RewardsService(MeterRegistry r) {
        this.calls = r.counter("rewards.requests");
        this.timer = r.timer("rewards.calculation.duration");
    }

    public CustomerRewardsResponse calculate(Long id) {
        calls.increment();
        return timer.record(() -> doCalculate(id));
    }
}
```

Expose Prometheus scrape endpoint at `/actuator/prometheus`.

### Distributed tracing

Add `micrometer-tracing-bridge-otel` + `opentelemetry-exporter-otlp`. Trace IDs propagate via `traceparent` header (W3C Trace Context). Each service contributes spans; in Grafana Tempo / Jaeger you see the whole chain.

---

## 18. API documentation: OpenAPI 3.1 / Swagger

The de-facto standard. Two paths:

1. **Code-first** — annotations on controllers, generate the spec at runtime. Use `springdoc-openapi-starter-webmvc-ui`. Easiest for greenfield Spring projects.
2. **Spec-first** — write `openapi.yaml` by hand, generate clients/servers from it. Better when multiple teams agree on a contract before code.

Code-first example:

```xml
<dependency>
  <groupId>org.springdoc</groupId>
  <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
  <version>2.8.6</version>
</dependency>
```

```java
@OpenAPIDefinition(
    info = @Info(title = "Rewards API", version = "v1",
                 description = "Reward points based on transactions"),
    servers = @Server(url = "/", description = "Local"))
@SpringBootApplication
public class App {}

@RestController
@RequestMapping("/api/rewards")
@Tag(name = "Rewards", description = "Customer reward points")
public class RewardsController {

    @GetMapping("/{id}")
    @Operation(summary = "Get reward points for a customer",
               responses = {
                 @ApiResponse(responseCode = "200", description = "Found"),
                 @ApiResponse(responseCode = "404", description = "Not found")})
    public CustomerRewardsResponse get(
        @Parameter(description = "Customer ID") @PathVariable Long id) { ... }
}
```

Default URLs:
- JSON spec: `/v3/api-docs`
- Swagger UI: `/swagger-ui.html`

---

## 19. Async, long-running, and streaming endpoints

### Async with `CompletableFuture` / `DeferredResult`

```java
@GetMapping("/reports")
public CompletableFuture<Report> reports() {
    return CompletableFuture.supplyAsync(() -> reportService.build());
}
```

Spring releases the servlet thread while the work runs. With Java 21 virtual threads (`spring.threads.virtual.enabled=true`), the gain over plain blocking is smaller — but async still composes nicely with non-blocking clients.

### Long-running task: 202 + status URL

```
POST /api/jobs           → 202 Accepted, Location: /api/jobs/abc
GET  /api/jobs/abc       → 200 with { "status": "running" } | "succeeded" + result
```

### Server-Sent Events (SSE)

```java
@GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public SseEmitter stream() {
    SseEmitter emitter = new SseEmitter(Duration.ofMinutes(30).toMillis());
    bus.subscribe(e -> emitter.send(SseEmitter.event().name("reward").data(e)));
    return emitter;
}
```

### WebSockets

Bidirectional. Use STOMP-over-WebSocket for pub/sub patterns; plain WebSocket for raw bidirectional channels.

---

## 20. Testing strategy

| Layer | Tool / annotation | What you assert |
|---|---|---|
| Unit | Plain JUnit + Mockito | Pure logic (e.g., `PointsCalculator`) |
| Web slice | `@WebMvcTest` + `MockMvc` | Routing, JSON binding, validation, error mapping |
| Persistence slice | `@DataJpaTest` | JPQL/native queries, schema |
| End-to-end | `@SpringBootTest` + `@AutoConfigureMockMvc` or `TestRestTemplate` | Full app, real wiring |
| Integration | Testcontainers | Real Postgres/Redis/Kafka in Docker |
| Contract | Spring Cloud Contract / Pact | Producer/consumer compatibility |
| Performance | k6, Gatling, JMeter | Throughput, p99 latency |

`MockMvc` example:

```java
@WebMvcTest(RewardsController.class)
class RewardsControllerTest {
    @Autowired MockMvc mvc;
    @MockBean RewardsService service;

    @Test void notFoundReturnsProblemDetail() throws Exception {
        when(service.calculateRewardsForCustomer(99L))
            .thenThrow(new CustomerNotFoundException(99L));
        mvc.perform(get("/api/rewards/99"))
           .andExpect(status().isNotFound())
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
           .andExpect(jsonPath("$.status").value(404))
           .andExpect(jsonPath("$.detail").value("Customer not found with id: 99"));
    }
}
```

---

## 21. Production checklist

- [ ] OpenAPI spec served, Swagger UI gated in prod (or behind auth).
- [ ] All endpoints versioned (`/api/v1/...`).
- [ ] DTOs separate from entities; JSON has stable field names.
- [ ] Bean Validation on every request body and query param.
- [ ] `@RestControllerAdvice` returning `ProblemDetail` for every error class.
- [ ] Pagination on every list endpoint; cap `size`.
- [ ] `Cache-Control` and `ETag` on cacheable resources.
- [ ] `If-Match` + `@Version` for concurrent updates.
- [ ] Idempotency-Key support for non-idempotent state changes (payments, etc.).
- [ ] Spring Security: stateless JWT, scope-based authorization, CORS, security headers, HSTS.
- [ ] Rate limiting at gateway and/or per-tenant.
- [ ] Structured JSON logs with `traceId`/`requestId`.
- [ ] Actuator: `/health` + `/prometheus` exposed; `env`/`mappings` locked down.
- [ ] Database migrations (Flyway/Liquibase). `ddl-auto=validate`. Connection pool tuned (HikariCP).
- [ ] gzip/brotli compression on.
- [ ] Timeouts on every outbound call. Circuit breakers (Resilience4j).
- [ ] Tests: unit + slice + at least one Testcontainers integration test in CI.
- [ ] Container image scanned (Trivy); SBOM published.
- [ ] Deprecation/sunset policy documented.

---

## 22. Anti-patterns

- **Verbs in URLs** (`/getRewards`, `/createCustomer`).
- **Returning JPA entities directly** — leaks schema, triggers lazy-load surprises through Jackson.
- **Returning `200 OK` with `{ "error": "..." }` instead of an HTTP error code.**
- **Empty `200` responses for "not found"** — always use 404.
- **Using `POST` for everything**.
- **Plural/singular inconsistency** (`/customers` and `/transaction`).
- **Float for money.**
- **Unbounded list endpoints.**
- **`ddl-auto=update` in production.**
- **Stack traces leaked in error bodies.**
- **Exposing internal IDs** when an opaque public ID is safer (e.g., for auth-scoped resources).
- **Leaking PII into logs/traces.**
- **Versioning by accident** — adding a new field is fine, but renaming or repurposing one is a breaking change disguised as a tweak.

---

## Appendix — A complete, idiomatic controller in one block

```java
@RestController
@RequestMapping("/api/v1/customers")
@Validated
@Tag(name = "Customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List customers")
    public Page<CustomerResponse> list(
            @RequestParam(required = false) String search,
            @ParameterObject @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return service.search(search, pageable).map(CustomerResponse::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a customer")
    public ResponseEntity<CustomerResponse> get(@PathVariable Long id) {
        Customer c = service.findById(id);
        return ResponseEntity.ok()
            .eTag("\"" + c.getVersion() + "\"")
            .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS))
            .body(CustomerResponse.from(c));
    }

    @PostMapping
    @Operation(summary = "Create a customer")
    public ResponseEntity<CustomerResponse> create(
            @Valid @RequestBody CreateCustomerRequest req,
            @RequestHeader(value = "Idempotency-Key", required = false) UUID idemKey,
            UriComponentsBuilder uri) {
        Customer saved = service.create(req, idemKey);
        URI location = uri.path("/api/v1/customers/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(CustomerResponse.from(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a customer")
    public ResponseEntity<CustomerResponse> replace(
            @PathVariable Long id,
            @RequestHeader("If-Match") String ifMatch,
            @Valid @RequestBody CustomerRequest req) {
        Customer updated = service.replace(id, parseEtag(ifMatch), req);
        return ResponseEntity.ok()
            .eTag("\"" + updated.getVersion() + "\"")
            .body(CustomerResponse.from(updated));
    }

    @PatchMapping(value = "/{id}", consumes = "application/merge-patch+json")
    public CustomerResponse patch(@PathVariable Long id, @RequestBody Map<String, Object> patch) {
        return CustomerResponse.from(service.merge(id, patch));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private static int parseEtag(String etag) {
        return Integer.parseInt(etag.replace("\"", "").replace("W/", ""));
    }
}
```

If you can write that file from memory, draw the request-lifecycle diagram, and explain each annotation and header — you're well-positioned for the API portion of any Java backend interview.
