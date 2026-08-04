# CLAUDE.md — Project conventions for the rewards interview-prep workspace

This file is loaded automatically into Claude's context when working in this repo. Keep it short, factual, and actionable.

## Repo identity

The `karma_yoga/rewards` repo is being used as a **technical interview prep workspace** for the user (Ravi Karnati — Senior Java/Spring Boot engineer at Evernorth, currently interviewing at Charter for a similar role).

The original purpose of the repo (a small Spring Boot rewards-points app) is preserved — but most active work is now in:
- `docs/prep/` — concept docs and Q&A drills, organized by topic
- `docs/prep/exercises/` — playbooks for hands-on coding exercises
- `src/main/java/com/learn/...` — exercise skeleton code (separate from the rewards app code under `com.retailer.app.rewards`)
- `src/test/java/com/learn/...` — paired test skeletons

## Hands-on exercise pattern

When the user asks for "exercises" or "hands-on" practice, follow this pattern:

1. **Skeleton, not solution.** Create classes/methods with **method signatures and comment blocks describing what to type** — not implementations. The user types the code; trial and error is the learning vehicle.
2. **Bootstrap classes are complete.** The runnable `*App.java` (or test infrastructure) is fully implemented so the skeleton compiles and runs. The user only fills in the conceptual files.
3. **TDD-friendly.** Provide paired test skeletons under `src/test/java/com/learn/...` mirroring the source tree.
4. **Comment headers explain:**
   - GOAL (one sentence)
   - WHAT TO TYPE (numbered steps with imports)
   - WHY THIS MATTERS (interview-relevant context)
   - VERIFY (expected console output or assertion)
   - BREAK IT (what to comment out / change to see the failure mode)
5. **Skeletons must compile.** Empty methods returning `null` / `-1` / `false` are fine — never leave incomplete syntax.
6. **Update playbooks.** Each batch of exercises gets a `README.md` (and `TESTS.md` for paired tests) under `docs/prep/exercises/<topic-slug>/`.

## When to create a SEPARATE Spring Boot app

The `rewards` project is one Maven module — fine for single-app exercises (DI, transactions, JPA, REST controllers, simple security).

For exercises that need **multiple apps, network communication, or specialized server setup**, use this workspace:

```
/Users/rkarnati/karma_yoga/50_career/web-api-dev
```

Use a separate app there when the topic involves:
- **Microservices** — gateway + multiple services calling each other
- **Spring Cloud Config** — config server + clients
- **Resilience4j with real downstream** — client app + flaky-server app
- **Distributed caching** — multiple Hazelcast nodes
- **Inter-service security** — OAuth2 with two services + an authz mock
- **Observability with full stack** — app + Prometheus / Grafana / Jaeger if useful

Each topic gets its own subdirectory under `web-api-dev/`:
```
/Users/rkarnati/karma_yoga/50_career/web-api-dev/
├── README.md
├── 05-resilience4j/
│   ├── README.md
│   ├── flaky-server/        ← separate Spring Boot app, own pom.xml
│   └── resilient-client/    ← separate Spring Boot app, own pom.xml
├── 12-microservices/
│   ├── README.md
│   ├── gateway/
│   ├── customer-service/
│   └── order-service/
└── ...
```

Each app under `web-api-dev/` is a **standalone Spring Boot project** with its own `pom.xml`, `application.yml`, and `mvn spring-boot:run`. Don't try to make them a single multi-module Maven build — independent is simpler for learning.

## Conventions across both workspaces

- **Java 21** — the panel's stack at the interviewing org. All `pom.xml` files use `<java.version>21</java.version>`. Take advantage of records, sealed classes, pattern matching for switch, and virtual threads where the example earns it.
- **Spring Boot 3.x.**
- **JUnit 5 + AssertJ + Mockito** for tests.
- **Constructor injection** (never field injection in skeletons or examples).
- **`org.assertj.core.api.Assertions.assertThat`** is the assertThat to use — NOT `AssertionsForClassTypes` (IntelliJ sometimes auto-imports the wrong one).
- **Records for DTOs** when the field set is final.
- **AssertJ everywhere in tests** — don't mix with JUnit's `assertEquals`.

## What this user already has

The user has been thorough and professional. The following docs already exist; reference them, don't duplicate:

- `docs/interview-prep/01-project-explanation.md` — rewards project walkthrough
- `docs/interview-prep/02-spring-and-spring-boot-tutorial.md` — concept tutorial
- `docs/interview-prep/03-restful-services-best-practices.md` — REST best practices
- `docs/interview-prep/04-interview-questions.md` — 135 Q&A
- `docs/interview-prep/05-scenario-based-questions.md` — scenario Q&A
- `docs/interview-prep/06-java-interview-questions.md` — 200 Java Q&A
- `docs/interview-prep/07-database-interview-questions.md` — DB Q&A
- `docs/interview-prep/08-self-introduction.md` — full self-intro doc with variants
- `docs/interview-prep/09-introduction-3-to-5-min.md` — pure 3-5 min script
- `docs/interview-prep/10-cram-sheet-12-questions.md` — final cram sheet
- `docs/prep/README.md` — 16-topic study plan (Tier 1 / Tier 2 / Tier 3)
- `docs/prep/01-spring-boot-fundamentals/{01-concepts.md,02-qa.md}` through topic 16 — the structured curriculum
- `docs/prep/exercises/spring-core/` — 5 exercises on DI/IoC/beans/config/scopes
- `docs/prep/exercises/spring-boot-fundamentals/` — 4 exercises on lifecycle/properties/profiles/conditional

## When the user asks "lets continue with topic X"

The pattern they like:
1. Read the relevant `01-concepts.md` first (or skim if you already have it in context).
2. Identify which sub-concepts aren't yet covered by existing exercises.
3. Build skeleton + paired test for each, following the conventions above.
4. Update the playbook README in `docs/prep/exercises/<topic-slug>/`.

## Tone

Direct, practical, senior-engineer-to-senior-engineer. The user has 12 years of Java experience and uses this stack at work — don't over-explain basics, but do call out gotchas they might not have articulated lately.

## Final note

When in doubt about whether something belongs in the rewards repo or the `web-api-dev` workspace: if it's a standalone class or a single-app demo, put it here. If it needs to talk to another running process, put it in `web-api-dev/`.
