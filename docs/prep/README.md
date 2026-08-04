# Panel Interview Prep — Senior Java/Spring Boot
## Tuesday May 12 @ 3:30 PM CT • Technical Round, No Coding

---

## How This Folder Works

**16 numbered topics, ordered by panel-asking probability for YOUR Evernorth stack.**

Each topic folder has exactly two files:
- `01-concepts.md` → **READ FIRST** — thorough explanation, like a tutorial. For when you want to understand, not just memorize.
- `02-qa.md` → **DRILL SECOND** — interview-ready Q&A. Read question, answer aloud, check.

You always go in this order: **understand the concept → practice answering aloud**. Reading Q&A without the concepts first leads to memorized answers that fall apart under follow-up.

---

## The 16 Topics (Ordered by Priority)

### 🔴 TIER 1 — Almost Certain (drill these hardest)
These are at the heart of your daily work at Evernorth. Panel WILL dig here.

| # | Topic | Why critical |
|---|---|---|
| 01 | Spring Boot Fundamentals | IoC, DI, auto-config, beans — the foundation every Spring question builds on |
| 02 | REST API Design | You build REST APIs daily; status codes, error handling, idempotency are table stakes |
| 03 | Spring Data — JPA & MongoDB | You use both daily; JPA fetching, MongoTemplate aggregations |
| 04 | Spring Service & Transactions | `@Transactional` rollback gotchas are one of the most-asked senior questions |
| 05 | Resilience4j | You use it for fault tolerance — circuit breaker, retry, bulkhead |
| 06 | Hazelcast Caching | Your distributed cache — must explain near-cache vs Redis vs EhCache |
| 07 | Databases & SQL | Joins, indexes, isolation levels, transactions, N+1 |
| 08 | Security — OAuth/Okta/JWT | Your Okta migration is THE story — be ready to walk through it |

### 🟡 TIER 2 — Very Likely
Standard senior topics. Likely several will be asked.

| # | Topic | Why important |
|---|---|---|
| 09 | Java Core | Collections, concurrency, OOP, equals/hashCode |
| 10 | Java 8–21 Features | Lambdas, streams, Optional, records, virtual threads |
| 11 | Design Patterns | "What patterns have you used?" — Strategy, Template Method, Adapter |
| 12 | Microservices Architecture | Gateway, discovery, saga, sync vs async, resilience |
| 13 | Testing | JUnit 5, Mockito, Spring test slices |

### 🟢 TIER 3 — Likely If Panel Goes Broader

| # | Topic | Why ready |
|---|---|---|
| 14 | Spring Cloud Config | You use it daily for externalized config |
| 15 | Observability Tooling | Splunk, Dynatrace, OpenShift, ArgoCD, LaunchDarkly — your dev/ops stack |

### ⚫ Always Asked
| # | Topic | Why critical |
|---|---|---|
| 16 | Behavioral & Self-Introduction | Every interview opens with "tell me about yourself"; STAR stories follow |

---

## Daily Schedule (Today is Thursday)

### Day 1 — Thursday (Today) — Concepts for Tier 1
Read concept docs (no Q&A yet). Build understanding.
- Topics 01, 02, 03, 04 — `01-concepts.md` only
- ~3-4 hours total
- Goal: by tonight, the Spring Boot picture is clear in your head

### Day 2 — Friday — Tier 1 Drill + Tier 1 Concepts (continued)
- Topics 01-04 → drill `02-qa.md` aloud
- Topics 05, 06, 07, 08 → read `01-concepts.md`
- ~4 hours

### Day 3 — Saturday — Tier 1 Q&A + Tier 2
- Topics 05-08 → drill `02-qa.md` aloud
- Topics 09, 10, 11, 12, 13 → read concepts + Q&A
- ~4-5 hours

### Day 4 — Sunday — Tier 3 + Behavioral + Mock
- Topics 14, 15 → concepts + Q&A
- Topic 16 → self-intro + STAR stories practice
- 30-min self-mock interview
- ~3-4 hours

### Day 5 — Monday morning — Final cram
- Skim Tier 1 Q&A (just the questions)
- Self-intro 3x
- Re-attempt anything that felt shaky
- ~2 hours

### Day 6 — Tuesday — Interview Day
- Light cram-sheet skim only
- Pre-interview routine (`16-behavioral-self-intro/02-qa.md` has the day-of plan)

---

## Today's Plan (Thursday — Right Now)

**Goal: Understand the foundations.** No memorizing. No Q&A drills. Just *get* the concepts.

Spend ~45-60 min on each:
1. `01-spring-boot-fundamentals/01-concepts.md`
2. `02-rest-api-design/01-concepts.md`
3. `03-spring-data-jpa-mongo/01-concepts.md`
4. `04-spring-service-transactions/01-concepts.md`

After each, close the doc and **explain the topic out loud** in your own words to a wall, a pet, or a recording of yourself. That's the comprehension test.

If something feels foggy, re-read that section. Don't move on with fog. **Today is for clarity, not speed.**

---

## How to Use Each Topic Folder

```
01-spring-boot-fundamentals/
├── 01-concepts.md     ← read carefully, take notes if helpful
└── 02-qa.md           ← drill aloud the day AFTER reading concepts
```

**Rule:** Never open `02-qa.md` for a topic before reading `01-concepts.md` first. Q&A without context produces brittle answers.

---

## Quick Reference Files (for tomorrow & beyond)

These are in the existing `PANEL-PREP-MAY12/` folder — keep using them:
- Self-introduction script → `PANEL-PREP-MAY12/reference/self-introduction-script.md`
- 12-question cram sheet → `PANEL-PREP-MAY12/reference/12-question-cram-sheet.md`
- Stuck recovery phrases → `PANEL-PREP-MAY12/reference/stuck-recovery-phrases.md`
- Confidence tips → `PANEL-PREP-MAY12/reference/confidence-tips.md`
- Behavioral STAR stories → `PANEL-PREP-MAY12/reference/behavioral-star-stories.md`

---

## You've Got This

You already know this material — you USE it every day at Evernorth. The job this week isn't to learn new things. It's to:
1. Refresh the parts of your brain you haven't articulated lately
2. Build muscle memory for explaining out loud under pressure

By Tuesday, the panel will see what your team sees at Evernorth: a senior engineer who knows their craft.

**Now open `01-spring-boot-fundamentals/01-concepts.md`.**
