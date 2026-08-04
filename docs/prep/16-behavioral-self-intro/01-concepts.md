# 16 — Behavioral & Self-Introduction: Concepts

## What This Topic Covers
- Your 3-5 minute self-introduction script
- The STAR framework
- 5 STAR stories every senior must have ready
- Project walkthrough rehearsal (Customer Support Portal)

This is **always asked**. Don't underestimate it.

Read time: ~20 min.

---

## 1. The Self-Introduction — Your Opening

The interview begins with "tell me about yourself." How you handle the next 3-5 minutes sets the tone for the entire panel.

### The 10-point flow (memorize the structure, not the words)

1. **Years + stack** (15s)
2. **Presentation tier** (20s)
3. **Web tier** (25s)
4. **Service tier** (30s)
5. **Persistence tier** (20s)
6. **Databases** (10s)
7. **Testing** (15s)
8. **DevOps & Tools** (25s)
9. **Methodology + version control** (15s)
10. **Current role + biggest impact** (45s)

Total: 3:00–4:30.

### The script (read aloud to internalize, don't memorize verbatim)

> "Sure, happy to. I have been working with Java/J2EE technologies for about 12 years.
>
> If we take an n-tier architecture, in the **presentation tier** I have experience with various view technologies — Angular, jQuery, HTML, and Bootstrap on earlier projects. On more recent work I've used React 18 with Redux for state management and Material-UI.
>
> In the **web tier**, I've worked with Spring MVC and Spring Boot 3 on Java 17. I've built REST controllers using `@RestController`, used DTOs and Bean Validation for request payloads, and handled errors as RFC 7807 ProblemDetail responses through `@RestControllerAdvice`.
>
> In the **service tier**, I've utilized Spring Core, Spring AOP, Spring Security, and JMS. I've also used Resilience4j for fault tolerance — configuring circuit breakers and retry patterns when calling slow downstream services.
>
> In the **persistence tier**, I have experience with Spring JDBC, Spring Data JPA, and Hibernate. I've also worked with Spring Data MongoDB using MongoTemplate for complex aggregation queries and custom repository implementations.
>
> I've worked with **Oracle, MySQL, PostgreSQL, and MongoDB**.
>
> For **testing**, I've used JUnit and Mockito with Spring Boot's testing slices. On my current project we maintain 90%+ code coverage.
>
> For **build and DevOps**, I've used Maven, Jenkins, OpenShift for containerization, ArgoCD with a GitOps workflow, GitHub Actions for CI/CD, and Splunk and Dynatrace for monitoring. I've used Spring Cloud Config for externalized property management and OpenShift secrets for secure credential storage.
>
> I've worked in both **Waterfall and Agile**, and with version control like Subversion and Git.
>
> Currently, I'm a **Senior Software Engineering Advisor at Evernorth in St. Louis**, on a Customer Support Portal project. I've developed RESTful APIs using Spring Boot 3, migrating legacy applications using REST controllers to a Spring Boot `@RestController` architecture and engineering around 8 RESTful microservice APIs on Java 17. For data, I've used MongoDB with Spring Data MongoDB.
>
> One of the bigger pieces of work I led was an **Okta SSO migration across 30+ microservices** spanning both the CSP Portal and the Admin Portal. I coordinated with onshore and offshore teams to validate the OAuth 2.0 and JWT authentication flows across all environments before production rollout.
>
> I'd be happy to dive into any of those areas in more detail."

### Pacing cues
- After "12 years" — pause briefly, eye contact with the camera
- After "30+ microservices" — slight emphasis (it's a number that lands)
- Final line "Happy to dive into any of those areas" — confident, open invitation
- DO NOT say "umm" between sections; pause silently
- DO NOT trail off ("...and yeah, that's about it"); end with the "happy to dive" line

### 30-second compressed version
If they say "30 seconds" or it's a quick screen, compress to:
> "12 years in Java/J2EE. Currently a Senior Software Engineering Advisor at Evernorth, working on a Customer Support Portal — Spring Boot 3 microservices on Java 17, MongoDB. I led an Okta SSO migration across 30+ microservices. Happy to expand on anything."

---

## 2. STAR Framework

Every behavioral question maps to STAR:
- **Situation** — context, briefly (15-20s)
- **Task** — what you needed to do (10s)
- **Action** — what YOU did (key concrete steps; 60s)
- **Result** — outcome with numbers (15s)

Each story should:
- Land in **90-120 seconds** total
- Include specific numbers (services, percentages, timeframes)
- Use "I" liberally — they're hiring you, not your team
- End with a clear **Result**

---

## 3. The Five STAR Stories Every Senior Needs

### Story 1 — Toughest Technical Challenge

**Source: Okta SSO migration across 30+ microservices**

- **Situation:** CSP and Admin Portals at Evernorth needed to migrate from session-based auth to Okta SSO with OAuth 2.0/JWT. 30+ services involved.
- **Task:** I was the technical lead coordinating onshore and offshore teams.
- **Action:**
  - Designed the OAuth 2.0 / JWT validation flow consistently across all services
  - Worked with each repo owner to update Spring Security config
  - Validated group permissions and route authorization
  - Set up multi-environment rollout (dev → SIT → UAT → prod)
  - Built fallback paths so partial migration didn't break dependent services
- **Result:** Successful production rollout with zero auth-related incidents. Team retained the pattern for new microservices going forward.

### Story 2 — Conflict / Disagreement

**Pick a real one.** Sample framing:

- **Situation:** During the JAX-RS to Spring Boot migration, a senior architect wanted to keep using the legacy error response format for backwards compatibility. I argued for adopting RFC 7807 ProblemDetail for the new endpoints.
- **Task:** Reach a decision both teams could ship.
- **Action:** Prepared a one-pager comparing the two formats and how clients consumed them. We had a 30-min design review. Compromised: new endpoints use ProblemDetail; legacy endpoints stay; we'd migrate clients gradually.
- **Result:** Both teams aligned. New endpoints have cleaner error handling; legacy has a deprecation timeline.

### Story 3 — Mentoring / Leadership

**Source: Tech-leading the Admin Portal user provisioning feature**

- **Situation:** Admin Portal feature for creating new users with role-based access. Two developers were newer to Spring Security.
- **Task:** Tech lead — needed to deliver and bring the team up to speed.
- **Action:**
  - 30-minute brown-bag on Spring Security filter chain and method-level security
  - Pair-programmed the first endpoint with each of them
  - Code review checklist focused on auth boundaries
  - Built shared utility helpers
- **Result:** Feature shipped on time. Both developers later took ownership of follow-up auth work without my hand-holding.

### Story 4 — Failure or Mistake

**Be honest.** Sample framing (adapt to a real one):

- **Situation:** Early in the JAX-RS → Spring Boot migration, I decided to keep the existing in-memory session store rather than move to a centralized one. Seemed simpler at the time.
- **Task:** Get the migration done within the sprint window.
- **Action:** Shipped with the in-memory store. Two months later, when we deployed a second pod for HA, sessions started getting lost on pod hops.
- **Result:** Spent a sprint migrating to Redis-backed sessions. Lesson: always plan for horizontal scale early. Cost was extra rework, but it became the architectural baseline for everything we built after.

### Story 5 — Project You're Most Proud Of

**Source: Latency reduction with caching, OR Okta migration**

- **Situation:** Customer Support API had a slow dashboard endpoint — about 800ms P95 — because it called several downstream services serially per customer.
- **Task:** Reduce latency without rewriting the entire flow.
- **Action:**
  - Profiled with Dynatrace — found 3 downstream calls that were repeatable per dashboard load
  - Introduced an in-process cache layer with TTL based on data freshness (60s for static lookups, 5s for status data)
  - Cache key included customer ID and tenant
  - Validated cache hit rates above 80% in load tests
- **Result:** P95 latency dropped from 800ms to about 320ms — roughly 60% reduction. Cache hit rate held steady in production. No correctness incidents.

---

## 4. STAR Story Anti-Patterns

❌ Too long — 4 minutes is too long; cut to 90-120 sec
❌ Too vague — "we did X, it was hard, we figured it out" lacks Action detail
❌ No numbers — "improved performance" is weak; "reduced P95 by 60%" lands
❌ All "we" — they're hiring YOU, use "I" liberally
❌ No Result — stories without outcomes feel incomplete

---

## 5. Project Walkthrough — The CSP Story

When asked "tell me about your project", walk through:

1. **What it is**: Customer Support Portal at Evernorth — internal tool for support agents to manage customer profiles, support tickets, and interaction logs.
2. **Stack**: React 18 frontend, Spring Boot 3 microservices on Java 17, MongoDB for documents, Hazelcast for caching, Resilience4j for fault tolerance, Okta SSO with OAuth 2.0/JWT.
3. **Architecture**: 30+ microservices behind an API gateway. Each service owns its data. Async events on Kafka where appropriate. Spring Cloud Config centralizes config.
4. **Deploy**: Helm chart per service, ArgoCD-managed GitOps to OpenShift. Canary rollouts via Route weighting. Dynatrace + Splunk for monitoring.
5. **My contributions**:
   - Migrated 8 legacy JAX-RS REST controllers to Spring Boot architecture
   - Led the Okta SSO migration across all 30+ services
   - Built the Admin Portal user provisioning feature
   - Designed and implemented the California Privacy Act compliance feature (DataPower bridge)
   - Migrated Transfer Mail History from legacy to React + Spring Boot stack
   - Maintained 90%+ test coverage

This is your "show me senior" moment — own the whole walkthrough. Senior candidates explain architecture and tradeoffs; junior candidates list features.

---

## 6. Questions YOU Should Ask at the End

When they say "any questions for us?", **always have 2-3 ready.** Saying "no" is a small red flag.

Pick from these:
1. "What's the team's biggest current technical challenge?"
2. "How does the team balance feature delivery with technical debt cleanup?"
3. "What's the deployment cadence and how does the team handle production incidents?"
4. "What does success look like for this role in the first 6 months?"
5. "Where does the team feel most stretched right now?"

These signal: you're thinking about contribution, codebase health, ops maturity, outcome ownership.

---

Move to `02-qa.md`.
