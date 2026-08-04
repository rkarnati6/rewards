# Code Review Findings - 2026-05-11

## Scope

Reviewed the current working tree for the Spring Boot rewards API in this repository. The review covered production code, tests, configuration, documentation, runtime behavior, and dependency shape.

## Verification Performed

- `./mvnw test`: passed, 41 tests, 0 failures, 0 errors.
- `./mvnw dependency:tree -Dscope=runtime`: completed successfully.
- Manual runtime checks with `./mvnw spring-boot:run`:
  - `GET /api/v1/rewards`: returned 200 with seeded rewards data.
  - `GET /api/rewards`: returned 500 because an unmapped route was handled as an unexpected exception.
  - `GET /api/v1/rewards?months=abc`: returned 400, but the message incorrectly said `Expected a numeric ID`.
  - `GET /h2-console/`: returned 200 and served the H2 console.

Note: the Spring Boot process was stopped after the manual checks. Maven reported exit code 143 from that manual termination, not from a startup failure.

## Severity Scale

- P1: user-visible correctness, reliability, or security issue that should be fixed before release.
- P2: material maintainability, scalability, or operational risk.
- P3: lower-risk improvement or hardening item.

## Findings

### P1 - Unmapped routes are converted into 500 Internal Server Error responses

**Files:** `src/main/java/com/retailer/app/rewards/exception/GlobalExceptionHandler.java:39-43`

The catch-all `@ExceptionHandler(Exception.class)` handles framework exceptions such as Spring MVC's `NoResourceFoundException` and converts them to a generic 500 response. A request to the README-documented `GET /api/rewards` endpoint returned:

```text
HTTP/1.1 500
{"status":500,"detail":"An unexpected error occurred","instance":"/api/rewards"}
```

The application logs show `NoResourceFoundException: No static resource api/rewards`, which should be a 404, not a server error.

**Impact:** Invalid or stale URLs look like backend failures. This pollutes monitoring, misleads API clients, and hides legitimate 404/405 framework behavior.

**Recommendation:** Remove the broad catch-all handler, narrow it to application-specific unexpected failures, or add explicit handlers for framework exceptions such as `NoResourceFoundException`, `NoHandlerFoundException`, `HttpRequestMethodNotSupportedException`, and media-type exceptions. Extending `ResponseEntityExceptionHandler` is a good fit for preserving Spring MVC's default status codes while still returning `ProblemDetail`.

### P1 - Public README documents endpoints that no longer exist

**Files:** `README.md:39-40`, `src/main/java/com/retailer/app/rewards/controller/RewardsController.java:25-72`

The README lists:

```text
GET /api/rewards
GET /api/rewards/{customerId}
```

The controller now exposes:

```text
GET /api/v1/rewards
GET /api/v1/customers/{customerId}/rewards
```

**Impact:** Anyone following the README calls the wrong API. Because of the P1 exception-handling issue above, the documented all-customers endpoint currently returns 500 instead of a useful 404.

**Recommendation:** Update the README and sample commands to the v1 routes. If old clients may exist, add compatibility mappings or redirects intentionally and cover both routes in controller tests.

### P2 - Development database settings are active in the default runtime profile

**Files:** `src/main/resources/application.properties:2-5`

The default configuration uses an in-memory H2 database, `spring.jpa.hibernate.ddl-auto=create-drop`, and `spring.h2.console.enabled=true`. A manual request to `/h2-console/` returned 200.

**Impact:** This is fine for a local assignment demo, but unsafe as a default deployable configuration. The database is wiped on restart, schema lifecycle is controlled by Hibernate, and the H2 console is exposed through the web app.

**Recommendation:** Move H2, `create-drop`, and the H2 console into a `local` or `dev` profile. Keep production defaults conservative, such as externalized datasource settings, disabled H2 console, and `ddl-auto=validate` or migrations with Flyway/Liquibase.

### P2 - Sample data is loaded unconditionally at startup

**Files:** `src/main/java/com/retailer/app/rewards/config/DataLoader.java:12-48`

`DataLoader` is a default `@Component` and inserts fixed customers and transactions every time the app starts.

**Impact:** The current H2 `create-drop` setting masks the problem. If the app is switched to a persistent database, every restart will duplicate customers and transactions. It also couples production startup to demo data dated in 2026.

**Recommendation:** Restrict this loader to a local/demo profile, make it idempotent, or replace it with profile-specific seed scripts/test fixtures.

### P2 - The all-customers endpoint is unbounded and aggregates in memory

**Files:** `src/main/java/com/retailer/app/rewards/controller/RewardsController.java:39-52`, `src/main/java/com/retailer/app/rewards/service/RewardsService.java:43-61`, `src/main/java/com/retailer/app/rewards/service/RewardsService.java:101-111`

`GET /api/v1/rewards` has no pagination and `RewardsService` loads all customers plus all matching transactions into memory before grouping them in Java.

**Impact:** This works for the sample dataset but will degrade quickly with real transaction volume. Large responses can tie up memory, database connections, and HTTP threads.

**Recommendation:** Add pagination or require a bounded customer/customer-set query. For aggregate rewards, push the grouping into the database with a query grouped by customer, year, and month, then map aggregate rows to DTOs.

### P2 - Repository query patterns need indexes for production-sized data

**Files:** `src/main/java/com/retailer/app/rewards/repository/TransactionRepository.java:12-20`, `src/main/java/com/retailer/app/rewards/entity/Transaction.java:14-30`

The repository filters and orders by `customer_id` and `date`, and also filters all transactions by `date`. The entity does not declare supporting indexes.

**Impact:** Larger transaction tables can require scans or expensive sorting for common reward queries.

**Recommendation:** Add indexes aligned to the query patterns, for example `(customer_id, date)` and possibly `(date)`. If moving to migrations, define them in the migration rather than relying only on JPA annotations.

### P3 - Type-mismatch errors hardcode "numeric ID" even for query parameters

**Files:** `src/main/java/com/retailer/app/rewards/exception/GlobalExceptionHandler.java:24-29`

`handleTypeMismatch` always returns `Expected a numeric ID`. This is wrong for `months`, confirmed by:

```text
GET /api/v1/rewards?months=abc
HTTP/1.1 400
Invalid value 'abc' for parameter 'months'. Expected a numeric ID.
```

**Impact:** Error responses are technically correct in status code but confusing for clients.

**Recommendation:** Build the message from the parameter name and required type. For example, `months must be an integer between 1 and 36`.

### P3 - Service methods trust controller-only validation for `months`

**Files:** `src/main/java/com/retailer/app/rewards/service/RewardsService.java:43-86`

The controller constrains `months` with `@Min(1)` and `@Max(36)`, but the service accepts any `Integer`. Calling the service directly with zero or a negative value produces unintended date windows.

**Impact:** Future internal callers, schedulers, or tests can bypass controller validation and receive surprising results.

**Recommendation:** Validate `months` in the service as well, or introduce a small validated value object for the reward window.

### P3 - Point totals can overflow silently for extreme values

**Files:** `src/main/java/com/retailer/app/rewards/service/PointsCalculator.java:20-37`, `src/main/java/com/retailer/app/rewards/dto/MonthlyRewards.java:7-13`, `src/main/java/com/retailer/app/rewards/dto/CustomerRewardsResponse.java:7-19`

The calculator uses `BigDecimal.intValue()` and the DTOs expose `int` totals. `intValue()` truncates and can overflow silently for very large amounts.

**Impact:** Retail sample values are safe, but the model has no guardrail if bad data or unusually large amounts enter the database.

**Recommendation:** Use `long` for points, enforce amount bounds, or use exact conversion after validation. Add tests for upper-bound behavior if limits are part of the domain.

### P3 - Domain integrity constraints are thin

**Files:** `src/main/java/com/retailer/app/rewards/entity/Customer.java:13-18`, `src/main/java/com/retailer/app/rewards/entity/Transaction.java:22-30`

`Transaction.amount` and `Transaction.date` are non-null, but there is no domain-level validation for positive transaction amounts, amount precision/scale, or non-blank customer names.

**Impact:** The current app has no write API, so this is low risk today. If ingestion is added, invalid persisted data can leak into reward calculations.

**Recommendation:** Add Bean Validation annotations and database constraints when transaction creation/import is introduced.

### P3 - Test coverage misses several API and operational edge cases

**Files:** `src/test/java/com/retailer/app/rewards/controller/RewardsControllerTest.java`, `src/test/java/com/retailer/app/rewards/controller/RewardsControllerIntegrationTest.java`

The suite is solid around reward math and normal controller paths, but it does not cover:

- Unknown routes preserving 404 behavior.
- README/API route compatibility.
- Non-numeric `months` error message.
- Profile gating for H2 console and seed data.
- Large all-customers result behavior or database-side aggregation.

The test run also emitted Mockito dynamic-agent warnings that can become build friction on future JDKs.

**Recommendation:** Add targeted MockMvc tests for the error contract and route contract, profile/config tests for local-only infrastructure, and build configuration for Mockito's Java agent if the project stays on newer JDKs.

## Positive Observations

- Reward calculation is isolated in `PointsCalculator` and has good boundary coverage.
- Monetary values use `BigDecimal`.
- The service uses an injectable `Clock`, which makes month-window tests deterministic.
- Controller validation covers positive customer IDs and bounded `months` values at the HTTP boundary.
- Integration tests exercise the API, persistence, serialization of `YearMonth`, and aggregation behavior.
- Fetch-join repository methods avoid a common N+1 issue for transaction/customer loading.

## Suggested Priority Order

1. Fix `GlobalExceptionHandler` so framework 404/405 errors are not returned as 500s.
2. Update README route documentation and add route-contract tests.
3. Move H2 console, `create-drop`, and seed data behind a local/demo profile.
4. Add clearer type-mismatch handling for `months`.
5. Decide whether all-customers aggregation must scale; if yes, add pagination and database-side aggregate queries with indexes.
