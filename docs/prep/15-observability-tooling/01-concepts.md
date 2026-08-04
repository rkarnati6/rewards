# 15 — Observability & Dev/Ops Tooling: Concepts

## What This Topic Covers
- Splunk: log aggregation, search, alerting
- Dynatrace: APM, distributed tracing, metrics
- OpenShift: K8s + Red Hat additions
- ArgoCD: GitOps continuous deployment
- LaunchDarkly: feature flags
- The "RED" method, SLOs, error budgets

Read time: ~25 min.

This combines all your dev/ops tools — these are likely if the panel goes broader.

---

## 1. Splunk — Log Aggregation

### What it does
Centralized log aggregation, search, dashboards, alerting. Apps emit logs (Spring Boot via Logback) → forwarder ships them to Splunk indexers → searchable via SPL (Search Processing Language).

### Structured logging
Every log line is JSON with named fields:
```json
{"timestamp":"2026-05-07T10:30:00Z","level":"INFO","app":"customer-service","traceId":"abc123","msg":"order placed","orderId":42}
```

Splunk parses fields cleanly; queries are fast. Alternative: regex-based field extraction at search time (slow). Always prefer structured.

Use `logstash-logback-encoder` for JSON output in Spring Boot.

### MDC (Mapped Diagnostic Context)
Per-thread context attached to every log line within a request scope:
```java
MDC.put("traceId", traceId);
try {
    // ... process ...
} finally {
    MDC.clear();
}
```

Critical for correlating logs across thousands of requests across 30+ services.

### SPL examples
```
index=app sourcetype=spring level=ERROR | stats count by app_name
index=app traceId="abc123" | sort _time         # full request trace
```

### Splunk alerts vs Dynatrace alerts
- **Splunk** is best for log-pattern alerts: "X happened N times in 5 minutes", business events, audit trails
- **Dynatrace** is best for performance/metric alerts: latency, error rate, infrastructure

---

## 2. Dynatrace — APM (Application Performance Monitoring)

### What it does
Auto-instrumented metrics, distributed traces, transaction breakdown by tier (web, service, DB), real-user monitoring, infrastructure metrics. Agents install on hosts/pods.

### PurePath traces
Dynatrace's distributed trace — captures the full call stack of a request across services, DB calls, external HTTP. Each span auto-instrumented; you don't write code. Lets you say: "this 1.5s request spent 1.2s in MongoDB query X" → directly find the bottleneck.

### What you get
- P50 / P95 / P99 latency per service / endpoint
- Throughput (requests per second)
- Error rate (% failed)
- Detailed transaction breakdown
- DB query analysis
- JVM metrics (heap, GC, threads)
- K8s/OpenShift infrastructure metrics
- AI-driven anomaly detection (some teams use; others ignore)

### How it integrates
OneAgent installs at the OS or container level. Auto-instruments JVM applications without code changes. Optional: Micrometer integration for custom business metrics.

---

## 3. The "RED" Method for Service Metrics

Three signals every service should report:
- **Rate** — requests per second
- **Errors** — % of requests failed
- **Duration** — latency (P50, P95, P99)

Tom Wilkie's framework. The minimum dashboard for any service. Both Splunk (from logs) and Dynatrace (from auto-instrumentation) can build these.

### "USE" method (for resources)
- **Utilization** — % of resource busy
- **Saturation** — work queued waiting for the resource
- **Errors** — error count

For CPU, memory, disk, network. Useful for infrastructure-side metrics.

---

## 4. SLO / SLI / SLA / Error Budget

- **SLI** (indicator): a measurable signal — e.g., "request error rate"
- **SLO** (objective): a target on the SLI — e.g., "99.9% of requests are non-5xx, measured over 30 days"
- **SLA**: external contractual promise — e.g., "99.5% uptime, refund if breached"
- **Error budget**: 1 − SLO. If SLO is 99.9% over 30 days, error budget is 43 minutes downtime per month

### Why error budgets matter
When you've burned through your error budget, **freeze risky deploys** until next window. Drives engineering vs product tradeoffs — "should we ship this risky feature this week, or stabilize?" SLOs answer.

---

## 5. OpenShift — Red Hat Kubernetes

### What it adds over vanilla K8s
- Built-in CI/CD (Pipelines via Tekton)
- Source-to-Image builds (build container from source code)
- **Routes** — superset of Ingress; built-in TLS edge termination, re-encryption, passthrough
- Operators ecosystem
- **Security Context Constraints (SCCs)** — hardened pod security; pods run as non-root + random UID by default
- Integrated monitoring stack (Prometheus, Grafana)

### Routes vs Ingress
Routes are OpenShift's superset of Ingress. Same host/path routing PLUS TLS modes built-in plus annotation-driven config without external controllers. On vanilla K8s you'd use Ingress + Ingress Controller (Nginx, HAProxy).

### SCCs
By default, OpenShift pods run as a non-root user with random UID. To run as root or use host networking, you need explicit SCC privileges. Forces secure defaults — many images that "work on K8s" need adjustment for OpenShift.

### Common pod issues
- **CrashLoopBackOff**: check logs (`oc logs <name>`, `oc logs <name> --previous`), `oc describe pod <name>` for events
- **OOMKilled**: pod exceeded memory limit; raise `resources.limits.memory`
- **SCC violation**: image tries to run as root → fails; either fix the image or grant SCC

---

## 6. ArgoCD — GitOps Continuous Deployment

### What is GitOps?
Git is the **single source of truth** for both application code AND deployment configuration. A GitOps tool watches Git and continuously syncs the cluster state to match.

### How ArgoCD works
1. Watches Git repos with K8s manifests / Helm charts / Kustomize
2. On commit, detects "out of sync" between Git (desired) and cluster (actual)
3. Either auto-syncs or waits for manual approval
4. UI shows app health, sync status, deployment history
5. Rollback = `git revert` + sync

### Why GitOps over traditional Jenkins-CD?
- Full audit trail (Git history)
- Rollback is just `git revert`
- Drift detection — if someone manually `kubectl apply`s, ArgoCD detects and reverts
- No `kubectl` credentials handed out
- Self-documenting — the Git repo IS the deployment state

You used ArgoCD at Evernorth for this exact reason.

---

## 7. Helm vs Kustomize

Both are ways to manage K8s manifests for multiple environments.

### Helm
Package manager for K8s. Bundles manifests as a "Chart" with templated values. Good for complex apps with many resources, parameterized for environments.

```
my-chart/
  Chart.yaml          # metadata
  values.yaml          # default values
  values-prod.yaml     # prod overrides
  templates/
    deployment.yaml    # uses {{ .Values.replicas }} placeholders
    service.yaml
```

### Kustomize
Overlays — base manifests + per-env patches without templates.
```
base/
  deployment.yaml      # generic deployment
overlays/
  prod/
    kustomization.yaml # references base + applies patches
    replicas-patch.yaml
```

Most teams use Helm for complex apps, Kustomize for environment-specific patches. They can be combined.

---

## 8. LaunchDarkly — Feature Flags

### What it does
Runtime config to gate features. Turn features on/off without redeploying. Use cases:
- Gradual rollouts (10% of users → 100%)
- Kill switches for risky changes
- A/B testing
- Per-customer enablement
- Separating deploy from release

### Beyond simple `if (flag)`
LaunchDarkly adds:
- **Targeting rules**: turn on for "users in beta group", "country=US", "user.id matches list"
- **Percentage rollouts**: enable for 10% of users, gradually increase
- **SDK with local cache + streaming updates**: changes propagate to all instances in seconds without restart
- **Audit log + per-environment**: track every flag change

### Integration in Spring Boot
```java
LDClient ldClient;   // injected

if (ldClient.boolVariation("new-checkout-flow", userContext, false)) {
    // new flow
} else {
    // old flow
}
```

User context includes user ID, attributes (groups, country, etc.) for targeting rules.

### Best practice — avoid flag debt
Treat each flag as having a lifespan:
- Short-lived (release flag) — remove after stable
- Medium (experiment) — remove after analysis
- Long-lived (kill switch, ops toggle) — keep

**Schedule flag cleanup quarterly.** Otherwise flags accumulate, code paths multiply, complexity wins.

---

## 9. Tying Back to Your Daily Work at Evernorth

You wrote: "Splunk and Dynatrace for monitoring. ArgoCD with GitOps workflow. OpenShift for containerization."

Be ready for:
- "Walk me through observing a slow request across 30 microservices." → Dynatrace PurePath trace gives you the path; Splunk with traceId gives you logs at each step
- "How does your team deploy?" → Helm chart in Git; ArgoCD auto-syncs to OpenShift; canary or blue-green via Route weighting; Dynatrace monitors the rollout
- "How do you change config without redeploying?" → Spring Cloud Config + `/actuator/refresh`, or LaunchDarkly for runtime flags
- "How would you debug a CrashLoopBackOff?" → `oc describe pod`, `oc logs --previous`, common causes (config, OOM, SCC)

---

## Q&A

**Q1. What's structured logging?**
> JSON output with named fields. Splunk parses cleanly, queries are fast. Alternative is regex-based extraction at search time (slow). Use `logstash-logback-encoder`.

**Q2. What's MDC?**
> Mapped Diagnostic Context — per-thread context attached to every log line. Set traceId in a filter; every log within that request includes it. Critical for cross-service log correlation.

**Q3. What does Dynatrace give you?**
> APM — auto-instrumented metrics, distributed traces (PurePath), transaction breakdown by tier, JVM/infrastructure metrics. No code changes; agents install at OS/container level.

**Q4. What's the RED method?**
> Three key signals for any service: **Rate** (requests per second), **Errors** (% failed), **Duration** (latency P50/P95/P99). Minimum dashboard for any service.

**Q5. What's an error budget?**
> 1 − SLO. If SLO is 99.9%, error budget is 43 min/month. When exhausted, freeze risky deploys until next window. Drives eng vs product tradeoffs.

**Q6. OpenShift vs vanilla K8s?**
> OpenShift adds: built-in CI/CD (Tekton), Source-to-Image, Routes (superset of Ingress), Operators ecosystem, hardened security (SCCs), integrated monitoring. Uses K8s underneath; `oc` ≈ `kubectl`.

**Q7. Routes vs Ingress?**
> Routes are OpenShift's superset of Ingress. Same routing PLUS TLS modes built-in (edge, re-encrypt, passthrough) plus annotation-driven config without external controllers. Vanilla K8s requires Ingress + Ingress Controller.

**Q8. What are SCCs?**
> Security Context Constraints — OpenShift's pod security defaults. Pods run as non-root + random UID. To run as root, need explicit SCC. Forces secure defaults.

**Q9. What is GitOps?**
> Git is the single source of truth for both code and deployment manifests. A tool (ArgoCD, Flux) continuously syncs cluster state to match Git. Rollback = git revert.

**Q10. ArgoCD vs Jenkins CD?**
> ArgoCD: pull-based, declarative, full audit via Git. Jenkins: push-based, imperative scripts. ArgoCD is cleaner for K8s — `kubectl` credentials don't leave the cluster; drift detection auto-reverts manual changes.

**Q11. Helm vs Kustomize?**
> Helm: package manager with templated charts, parameterized for envs. Good for complex apps. Kustomize: overlays — base + per-env patches without templates. Simpler for env differences. Often combined.

**Q12. What are feature flags and why use LaunchDarkly?**
> Runtime config to gate features without redeploys. LaunchDarkly adds: targeting rules, percentage rollouts, streaming updates (no restart), audit log, per-environment management. Beyond a simple `if (flag)` — handles complex rollout logic.

**Q13. How do you avoid flag debt?**
> Treat each flag as having a lifespan. Short-lived (release flags) — remove after stable. Schedule quarterly cleanup. Tag by intent. Flags accumulate without discipline.

**Q14. How do you debug a CrashLoopBackOff?**
> `oc describe pod <name>` — events at the bottom show why. `oc logs <name>` — current. `oc logs <name> --previous` — last crash. Common causes: bad config, missing env var, OOMKilled (raise memory), failing readiness probe, SCC violation, dependency unreachable.

**Q15. How do you do canary deployments in OpenShift?**
> Route weighting — `oc set route-backends my-route v1=90 v2=10` routes 10% of traffic to v2. Monitor in Dynatrace; if healthy, gradually shift weight to 100% v2. Or use a service mesh (Istio) for more sophisticated traffic shifting.
