# 02 — REST API Design: Concepts

## What This Topic Covers
- What REST actually is (and isn't)
- HTTP method semantics and idempotency
- Path vs query parameters
- Status codes that matter
- Error response design (RFC 7807 ProblemDetail)
- Request validation
- Versioning strategies
- HATEOAS, content negotiation, pagination

Read time: ~45 min. This is what you BUILD every day — the panel will assume you know it cold.

---

## 1. What REST Actually Means

REST (Representational State Transfer) is an **architectural style** described by Roy Fielding in his 2000 dissertation. It's not a protocol; it's a set of constraints. The "REST" in your APIs is really "RESTish" — most production APIs follow some constraints loosely.

The constraints:

| Constraint | What it means |
|---|---|
| **Client-server** | Clear separation. Server owns state; client owns UI. |
| **Stateless** | Each request contains everything the server needs. No server-side session state. |
| **Cacheable** | Responses can be marked cacheable (via `Cache-Control`, `ETag`). |
| **Uniform interface** | Resource-based URLs, standard HTTP verbs, self-descriptive messages, hypermedia (HATEOAS). |
| **Layered system** | Client doesn't know if it's talking to the actual server, a proxy, or a load balancer. |
| **Code on demand** (optional) | Server can send executable code to client (rarely used). |

**In practice**: most "REST" APIs do client-server, cacheable, layered. They mostly ignore HATEOAS. They're stateless except for auth tokens.

### What "stateless" really means
Each HTTP request must contain all info the server needs to process it. Server keeps no session in memory. This is why JWT works so well for REST — the token IS the identity, embedded in every request.

If your API needs sessions (cookies + server-side state), it's **not strictly REST**. That's fine — most enterprise APIs aren't strictly REST. The point is: stateless APIs scale horizontally without sticky sessions or shared session stores.

---

## 2. HTTP Methods (Verbs) and Their Semantics

| Method | Purpose | Idempotent? | Safe? | Typical body |
|---|---|---|---|---|
| **GET** | Retrieve | ✅ | ✅ | None |
| **HEAD** | Retrieve metadata | ✅ | ✅ | None |
| **OPTIONS** | Discover capabilities | ✅ | ✅ | None |
| **POST** | Create / non-idempotent action | ❌ | ❌ | Usually |
| **PUT** | Replace entire resource | ✅ | ❌ | Yes |
| **PATCH** | Partial update | ❌ (depends on payload) | ❌ | Yes |
| **DELETE** | Remove | ✅ | ❌ | Usually none |

**Safe** = no side effects on the server (read-only).
**Idempotent** = calling it N times has the same effect as calling it once.

### Why idempotency matters

The network is unreliable. Clients retry. If a client sends `POST /payments` and never sees the response, did the payment happen? Maybe — and a retry creates a duplicate.

Idempotent operations are safe to retry: a second `PUT /users/42` with the same body just re-replaces the user. A second `DELETE /users/42` returns 404 (already gone) but no extra harm.

POSTs are non-idempotent by default. To make them safe to retry: use an **idempotency key** — a client-supplied unique header like `Idempotency-Key: 123abc`. Server tracks the key and de-duplicates retries.

```http
POST /api/payments HTTP/1.1
Idempotency-Key: 9c8c3f1e-...
Content-Type: application/json

{ "amount": 50, "currency": "USD" }
```

This is how Stripe, Adyen, and most modern payment APIs work.

---

## 3. Resource Modeling — URLs as Nouns

**Rule:** URLs identify resources (things), not actions (verbs).

```
✅ GET    /api/customers              ← list
✅ GET    /api/customers/42           ← single
✅ POST   /api/customers              ← create
✅ PUT    /api/customers/42           ← replace
✅ PATCH  /api/customers/42           ← partial update
✅ DELETE /api/customers/42           ← delete

✅ GET    /api/customers/42/orders    ← sub-resource
✅ POST   /api/customers/42/orders    ← create order for this customer

❌ GET    /api/getCustomer?id=42      ← URL has a verb
❌ POST   /api/customer/createNew     ← URL has a verb
❌ GET    /api/listAllCustomers       ← URL has a verb
```

The HTTP method IS the verb. Don't repeat it in the URL.

### When verbs ARE OK

For non-CRUD operations that don't fit neatly:

```
POST /api/orders/42/cancel        ← cancel is an action
POST /api/customers/42/anonymize  ← GDPR right-to-be-forgotten
POST /api/auth/login              ← authentication isn't a CRUD
```

Use POST + a verb path. These are sometimes called "controller resources" in API design lit.

---

## 4. Path Parameters vs Query Parameters

**Path parameters identify a resource. Query parameters filter, sort, paginate, or refine.**

| Use path for | Use query for |
|---|---|
| Resource identity (`/customers/{id}`) | Filtering (`?status=active`) |
| Hierarchy (`/customers/{id}/orders/{orderId}`) | Sorting (`?sort=name,asc`) |
| Required uniqueness | Pagination (`?page=2&size=20`) |
|  | Optional refinement |

### The decision rule
> "If removing the value still gives a valid URL, it's a query param."

```
✓ GET /api/customers/42                  ← can't remove "42"; identity
✓ GET /api/customers?city=Seattle        ← can remove "?city=..."; just lists all customers
✗ GET /api/customers?id=42               ← wrong; id is identity, not filter
✗ GET /api/customers/Seattle             ← wrong; city is a filter, not identity
```

### A common pattern your team probably uses
```
GET /api/customers?status=active&type=premium&page=2&size=20&sort=createdAt,desc
```
Filters (`status`, `type`), pagination (`page`, `size`), sorting (`sort`).

---

## 5. HTTP Status Codes — Get Fluent

The panel will ask "what status would you return for X" several times. Memorize these.

### 2xx — Success
| Code | Meaning | When |
|---|---|---|
| **200 OK** | Generic success | GET, PUT (returning resource), PATCH |
| **201 Created** | Resource created | POST creating a new resource. **Set `Location` header to the new URL.** |
| **202 Accepted** | Request received, will process async | Job queued; not yet done |
| **204 No Content** | Success, no body to return | DELETE, PUT/PATCH that doesn't return the resource |

### 3xx — Redirection
| Code | When |
|---|---|
| **301 Moved Permanently** | Resource moved; clients should update bookmarks |
| **304 Not Modified** | Conditional GET — client's cached copy is still valid |

### 4xx — Client Errors
| Code | When |
|---|---|
| **400 Bad Request** | Generic invalid request — malformed JSON, missing required field |
| **401 Unauthorized** | NO valid auth credentials provided. Confusingly named — should be "Unauthenticated" |
| **403 Forbidden** | Authenticated, but not allowed |
| **404 Not Found** | Resource doesn't exist |
| **405 Method Not Allowed** | Wrong HTTP method (e.g., DELETE on read-only endpoint) |
| **409 Conflict** | Resource state conflicts with request — duplicate creation, optimistic-lock failure, version mismatch |
| **422 Unprocessable Entity** | Request well-formed but semantically wrong — validation failures |
| **429 Too Many Requests** | Rate limit hit. Include `Retry-After` header |

### 5xx — Server Errors
| Code | When |
|---|---|
| **500 Internal Server Error** | Generic — unhandled exception |
| **502 Bad Gateway** | Downstream service returned an invalid response |
| **503 Service Unavailable** | Service down (maintenance, overloaded). Include `Retry-After` |
| **504 Gateway Timeout** | Downstream service timed out |

### Two judgment calls people often get wrong

**400 vs 422** — both are client errors with bad data. Convention: 400 = malformed (bad JSON, invalid type). 422 = well-formed but business-rule violation (e.g., birthDate in the future). Many APIs just use 400 for both — fine, but be consistent.

**401 vs 403** — 401 = "I don't know who you are" (no token, expired token). 403 = "I know who you are, but you can't do this" (logged in but missing role).

---

## 6. Error Response Design — RFC 7807 ProblemDetail

Pre-2020, every API had its own error format. Now the standard is **RFC 7807 ProblemDetail**:

```json
{
  "type": "https://errors.evernorth.com/validation-failed",
  "title": "Validation failed",
  "status": 400,
  "detail": "Email is required",
  "instance": "/api/customers",
  "errors": [
    { "field": "email", "message": "must not be blank" },
    { "field": "age", "message": "must be at least 18" }
  ]
}
```

Standard fields: `type`, `title`, `status`, `detail`, `instance`. Plus extension members for app-specific data.

Spring 6+ has built-in `ProblemDetail`:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> Map.of("field", fe.getField(), "message", fe.getDefaultMessage()))
            .toList());
        return pd;
    }

    @ExceptionHandler(Exception.class)              // catch-all
    public ProblemDetail handleAll(Exception ex) {
        log.error("Unhandled error", ex);
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }
}
```

### Why `@RestControllerAdvice`?

It's `@ControllerAdvice + @ResponseBody`. Catches exceptions across **every** controller in the app. One central place for error handling.

**Resolution order:**
1. Controller-local `@ExceptionHandler` wins
2. More specific exception type wins
3. Otherwise the global advice catches

---

## 7. Request Validation with Bean Validation

Use JSR-380 (Bean Validation) annotations on DTOs:

```java
public record CreateCustomerRequest(
    @NotBlank @Size(max = 100) String name,
    @Email String email,
    @Min(18) int age,
    @Pattern(regexp = "^\\+?[0-9]{10,15}$") String phone
) {}
```

Then in the controller:

```java
@PostMapping
public ResponseEntity<CustomerDto> create(@Valid @RequestBody CreateCustomerRequest req) {
    Customer c = service.create(req);
    return ResponseEntity.created(URI.create("/api/customers/" + c.getId())).body(toDto(c));
}
```

The `@Valid` annotation triggers validation before the method runs. Failures throw `MethodArgumentNotValidException` — your `@RestControllerAdvice` translates it into a 400 ProblemDetail.

### Common validation annotations

| Annotation | Use |
|---|---|
| `@NotNull` | Field must not be null |
| `@NotBlank` | String must not be null, empty, or whitespace |
| `@NotEmpty` | Collection/String must have at least 1 element |
| `@Size(min, max)` | String/collection length |
| `@Min(N)` / `@Max(N)` | Numeric range |
| `@Email` | Valid email format |
| `@Pattern(regexp)` | Custom regex |
| `@Past` / `@Future` | Date temporal |

---

## 8. Versioning Strategies

When you make a breaking change, you need to support old clients while moving forward.

### Three patterns:

**1. URI versioning** (most common)
```
/api/v1/customers
/api/v2/customers
```
Pros: visible, easy to test in browser, easy to route at gateway.
Cons: violates "URLs identify resources, not versions" purism. Most teams don't care.

**2. Header versioning**
```
GET /api/customers
Accept: application/vnd.evernorth.v2+json
```
Pros: cleaner URLs, more REST-pure.
Cons: invisible in URLs, harder to debug, can't paste in browser.

**3. Query parameter versioning** (discouraged)
```
GET /api/customers?version=2
```
Pros: simple.
Cons: caching gets confused; URL params are usually filters.

**Pick URI versioning** unless you have a strong organizational reason.

### What's a breaking change?

- Removing a field
- Renaming a field
- Changing a field's type
- Adding a required field to a request
- Changing semantic meaning of a field
- Changing status code semantics

Non-breaking (no version bump needed):
- Adding a new optional field
- Adding a new endpoint
- Adding a new optional query param

---

## 9. Pagination

Two patterns:

### Offset-based pagination (simple, common)
```
GET /api/customers?page=2&size=20
```
DB query: `LIMIT 20 OFFSET 40`.

Pros: simple. Easy to jump to any page.
Cons: **slow on deep pages** (DB has to fetch + discard 40 rows). **Inconsistent** if data changes during pagination — you might see the same row twice or skip rows.

### Cursor-based pagination (scalable)
```
GET /api/customers?cursor=eyJpZCI6MTAwMH0&size=20
```
DB query: `WHERE id > :lastSeenId ORDER BY id LIMIT 20`.

Pros: O(log n) regardless of page depth. Stable as new rows are added.
Cons: can't jump to "page 1000" (must walk).

**Use cursor for**: large data sets, infinite scroll, real-time feeds.
**Use offset for**: admin tables, small data sets where users actually click "page 5".

### Response shape
```json
{
  "data": [ ... ],
  "page": { "number": 2, "size": 20, "totalElements": 1234, "totalPages": 62 },
  "links": {
    "self":  "/api/customers?page=2&size=20",
    "first": "/api/customers?page=0&size=20",
    "next":  "/api/customers?page=3&size=20",
    "prev":  "/api/customers?page=1&size=20"
  }
}
```

---

## 10. HATEOAS — Hypermedia as the Engine of Application State

The "uniform interface" REST constraint says responses should include hyperlinks to related resources, so clients can navigate without hard-coding URLs.

```json
{
  "id": 42,
  "name": "Alice",
  "_links": {
    "self":   { "href": "/api/customers/42" },
    "orders": { "href": "/api/customers/42/orders" },
    "anonymize": { "href": "/api/customers/42/anonymize" }
  }
}
```

Most enterprise APIs **don't** do strict HATEOAS — clients hard-code URLs. The cost-benefit doesn't pencil out for typical apps. Mention it as something you understand, but say "in practice we use OpenAPI for discoverability instead of HATEOAS hyperlinks."

---

## 11. Content Negotiation

Clients say what format they want via the `Accept` header. Servers say what they're sending via `Content-Type`.

```http
GET /api/customers/42
Accept: application/json
```

Spring auto-handles this — you return a Java object, Spring sees `Accept: application/json` and serializes via Jackson. If you also support XML (rare), add a Jackson XML module.

You can also negotiate by query param: `?format=json` — useful for browser testing.

---

## 12. Caching with HTTP Headers

```http
HTTP/1.1 200 OK
Cache-Control: public, max-age=300
ETag: "v3.42.0-c89f..."
Last-Modified: Mon, 06 May 2026 09:00:00 GMT
```

`Cache-Control` tells caches (browser, CDN, gateway) how long the response is valid.
`ETag` is a hash; client sends it back on subsequent requests as `If-None-Match`. Server returns **304 Not Modified** if unchanged — no body, fast.
`Last-Modified` is similar but timestamp-based; client uses `If-Modified-Since`.

For mutable resources, use `private` or `no-cache` to prevent shared caching.

---

## 13. Putting It All Together — A Real Spring Boot REST Controller

```java
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor          // Lombok — generates constructor from final fields
public class CustomerController {

    private final CustomerService service;

    // GET list with pagination + filtering
    @GetMapping
    public Page<CustomerDto> list(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = DESC) Pageable pageable) {
        return service.findAll(status, pageable).map(CustomerDto::from);
    }

    // GET single
    @GetMapping("/{id}")
    public CustomerDto get(@PathVariable long id) {
        return CustomerDto.from(service.findById(id));   // throws if not found → 404 in advice
    }

    // POST create
    @PostMapping
    public ResponseEntity<CustomerDto> create(@Valid @RequestBody CreateCustomerRequest req) {
        Customer c = service.create(req);
        URI location = URI.create("/api/customers/" + c.getId());
        return ResponseEntity.created(location).body(CustomerDto.from(c));
    }

    // PATCH partial update
    @PatchMapping("/{id}")
    public CustomerDto update(@PathVariable long id, @Valid @RequestBody UpdateCustomerRequest req) {
        return CustomerDto.from(service.update(id, req));
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
```

This is what your Customer Support Portal endpoints look like. The panel may ask you to design something similar live.

---

## 14. Tying Back to Your Daily Work at Evernorth

In your CSP project:
- You migrated legacy JAX-RS to `@RestController` — the modern Spring approach
- You used DTOs (records work great as DTOs in Java 17+) with Bean Validation
- You handle errors as ProblemDetail through `@RestControllerAdvice`
- You version via URL path
- Authentication is Bearer JWT (Okta) — no cookies, fully stateless

If asked "how would you design a REST API for X", walk through:
1. Identify the resources (nouns)
2. Map operations to HTTP methods
3. Pick path vs query params (per the rule above)
4. Pick status codes for each outcome
5. Define error response format
6. Choose versioning strategy
7. Add pagination if listing
8. Document with OpenAPI/Swagger

That's senior thinking. Junior candidates jump to "I'd write a controller". Senior candidates design the contract first.

---

## 15. Test Your Understanding

Without re-opening this file:

1. What's the difference between idempotent and safe?
2. Status code for: created resource, validation error, not authenticated, not authorized, conflict, rate limit?
3. When do you use path vs query params? Give the rule.
4. What's `@RestControllerAdvice` and how does its resolution order work?
5. RFC 7807 ProblemDetail — name 4 standard fields.
6. Why is offset-based pagination slow on deep pages?
7. Is HATEOAS commonly implemented in production? Why or why not?

If you can walk through these, you're ready for the Q&A.

---

## Next

Move to `03-spring-data-jpa-mongo/01-concepts.md`.
