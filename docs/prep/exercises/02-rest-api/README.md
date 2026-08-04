# Topic 02 — REST API Design: Hands-on

A small REST app you build piece by piece. Single Spring Boot app under `com.learn.rest`.

## Files

```
src/main/java/com/learn/rest/
├── RestApiApp.java                 (bootstrap — runs on port 8081)
├── WidgetController.java           ← TODO  (CRUD endpoints)
├── WidgetService.java              (already complete — in-memory store)
├── CreateWidgetRequest.java        ← TODO  (record + Bean Validation)
├── WidgetResponse.java             (already complete — DTO)
└── GlobalExceptionHandler.java     ← TODO  (@RestControllerAdvice + ProblemDetail)
```

## What you'll build

1. **Controller** with all five HTTP verbs:
   - `GET /api/widgets` (list, with `?status=` query filter)
   - `GET /api/widgets/{id}` (single)
   - `POST /api/widgets` (create — return 201 + Location)
   - `PATCH /api/widgets/{id}` (partial update)
   - `DELETE /api/widgets/{id}` (return 204)

2. **Validation** — `@NotBlank`, `@Min`, `@Pattern` on the request record.

3. **Exception handler** with three handlers:
   - `WidgetNotFoundException` → 404
   - `MethodArgumentNotValidException` → 400 with field errors
   - generic `Exception` → 500

## Try it

```bash
mvn -q exec:java -Dexec.mainClass="com.learn.rest.RestApiApp"
```

In another terminal:
```bash
# 1. Create
curl -i -X POST http://localhost:8081/api/widgets \
  -H 'Content-Type: application/json' \
  -d '{"name":"Hammer","price":1999,"status":"ACTIVE"}'

# 2. Validation error
curl -i -X POST http://localhost:8081/api/widgets \
  -H 'Content-Type: application/json' \
  -d '{"name":"","price":-1,"status":"NOPE"}'
# → 400 ProblemDetail with errors[]

# 3. List with filter
curl http://localhost:8081/api/widgets?status=ACTIVE

# 4. Not found
curl -i http://localhost:8081/api/widgets/999
# → 404 ProblemDetail
```

## See also

This exercise mirrors the techniques in `docs/interview-prep/03-restful-services-best-practices.md` — section 1-7. The cram-sheet question 9 ("Global exception handling") has the answer pattern.
