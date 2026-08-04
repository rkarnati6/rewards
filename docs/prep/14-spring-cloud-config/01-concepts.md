# 14 — Spring Cloud Config: Concepts

## What This Topic Covers
- What Spring Cloud Config is and why
- Config Server architecture
- Profile-specific config
- @RefreshScope and runtime config refresh
- Spring Cloud Bus for cluster-wide refresh
- Secrets handling

Read time: ~15 min.

---

## 1. The Problem It Solves

In a 30-microservice system, where does each service's config live?

**Bad option 1**: hardcoded in each service. Changing log levels requires a redeploy.
**Bad option 2**: each service has its own config files. No central audit; drift across services.
**Bad option 3**: K8s ConfigMaps — works but coupled to K8s; no Git history for config changes.

**Spring Cloud Config**: centralized, Git-backed config server. All services pull their config from one place. Git history = full audit trail.

---

## 2. The Architecture

```
┌─────────────────┐
│  Git Repository │   ← config files: application.yml, customer-service.yml,
│  (config repo)  │      customer-service-dev.yml, customer-service-prod.yml
└────────┬────────┘
         │ pulls
         ▼
┌─────────────────┐
│  Config Server  │   ← Spring Boot app with @EnableConfigServer
│  (Spring Cloud) │      Reads config repo on demand
└────────┬────────┘
         │ HTTP
         ▼
┌─────────────────┐
│  Microservice   │   ← spring-cloud-starter-config
│  (your app)     │      Fetches config at startup from Config Server
└─────────────────┘
```

---

## 3. Config Server Setup

```java
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApp { ... }
```

```yaml
# Config Server's application.yml
server:
  port: 8888
spring:
  cloud:
    config:
      server:
        git:
          uri: https://github.com/evernorth/csp-config
          search-paths: '{application}'              # subfolders per app
          default-label: main
```

The Config Server fetches files like `customer-service.yml`, `customer-service-prod.yml` from the Git repo on demand.

---

## 4. Client Setup

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-config</artifactId>
</dependency>
```

```yaml
# customer-service's application.yml (or bootstrap.yml in older versions)
spring:
  application:
    name: customer-service
  config:
    import: configserver:http://config-server:8888
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:default}
```

On startup, customer-service fetches `{name}-{profile}.yml` from the config server. Spring Boot 2.4+ uses `spring.config.import`; older versions use `bootstrap.yml`.

---

## 5. Profile-Specific Config

The Config Server resolves these (in order, later wins):
1. `application.yml` — defaults shared across all apps
2. `application-{profile}.yml` — defaults for that profile
3. `{app-name}.yml` — app-specific defaults
4. `{app-name}-{profile}.yml` — app + profile specific

So `customer-service-prod.yml` overrides anything in `application.yml` and `customer-service.yml`.

---

## 6. `@RefreshScope` — Runtime Config Refresh

Annotate a bean to make its properties re-injected when `/actuator/refresh` is hit:

```java
@RestController
@RefreshScope
public class FeatureController {

    @Value("${feature.new-checkout.enabled:false}")
    private boolean newCheckoutEnabled;

    @GetMapping("/feature")
    public String show() {
        return "newCheckoutEnabled=" + newCheckoutEnabled;
    }
}
```

When you POST to `/actuator/refresh`, Spring re-injects the values from Config Server WITHOUT restarting the app.

### Caveats
- Heavy beans (DataSource, EntityManagerFactory) shouldn't be `@RefreshScope` — restart is safer
- Refresh re-creates the bean → may have brief inconsistency

---

## 7. Spring Cloud Bus — Cluster-Wide Refresh

When you have 10 replicas of customer-service, refreshing each one individually is tedious. Spring Cloud Bus broadcasts refresh events via a message broker (RabbitMQ or Kafka):

```
1. POST to /actuator/bus-refresh on ANY replica
2. That replica publishes a refresh event to RabbitMQ
3. ALL replicas (subscribed to the bus) receive the event
4. Each replica re-fetches its config and reinjects into @RefreshScope beans
```

One curl, all replicas updated.

---

## 8. Secrets Handling — NOT in Plain Git

Plain Git config exposes secrets in PRs. Bad. Options:

### HashiCorp Vault (Spring Cloud Config Vault backend)
```yaml
spring:
  cloud:
    config:
      server:
        vault:
          host: vault.evernorth.internal
          port: 8200
          backend: secret
```
Vault stores secrets encrypted; only authorized apps can read them.

### AWS Secrets Manager / Azure Key Vault / GCP Secret Manager
Cloud-native secret managers — native integrations with Spring Boot.

### OpenShift Secrets
Mounted into pods as env vars or files. NOT encrypted at rest by default (encryption is configurable).

### Recommendation
Use Spring Cloud Config for non-sensitive properties (URLs, log levels, feature flags). Use Vault or OpenShift Secrets for actual secrets (DB passwords, API keys, tokens).

---

## 9. Tying Back to Your Daily Work at Evernorth

You wrote: "I've used Spring Cloud Config for externalized property management and OpenShift secrets for secure credential storage."

Be ready for:
- "How do you change log level in production without a redeploy?" → Spring Cloud Config + `@RefreshScope` + `/actuator/refresh`, OR Actuator's `/loggers` endpoint
- "What's the difference between Spring Cloud Config and Kubernetes ConfigMaps?" → SCC is centralized + Git-backed + works across K8s/non-K8s. ConfigMaps are K8s-native, simpler, but less audit trail and tied to K8s.
- "How do you handle secrets?" → SCC for non-sensitive props + Vault or OpenShift Secrets for sensitive

---

## Q&A

**Q1. What is Spring Cloud Config?**
> A centralized configuration server backed by Git (or Vault, JDBC, Native). Microservices fetch their `application.yml` properties from it at startup. Single source of truth for environment-specific config; Git history = full audit.

**Q2. What's `@RefreshScope`?**
> A bean scope that re-instantiates the bean when `/actuator/refresh` is hit. Properties are re-injected from the latest Config Server values WITHOUT restarting the app. Useful for log levels, feature flags. Don't use on heavy beans like DataSources.

**Q3. What's Spring Cloud Bus?**
> Broadcasts refresh events to all replicas via a message broker (RabbitMQ or Kafka). One POST to `/actuator/bus-refresh` on any replica propagates to all. Without it, you'd have to refresh each instance individually.

**Q4. Where do secrets live?**
> NOT in plain Git Config. Use HashiCorp Vault (Spring Cloud Config Vault backend), AWS Secrets Manager, or OpenShift Secrets. Spring Cloud Config for non-sensitive properties; secret manager for credentials.

**Q5. Bootstrap.yml vs application.yml?**
> Pre-Spring Boot 2.4: `bootstrap.yml` was loaded BEFORE `application.yml` and used to bootstrap the config client (set spring.application.name, config server URL). Spring Boot 2.4+: use `spring.config.import=configserver:...` in `application.yml` instead. Cleaner.

**Q6. What's the precedence order for config?**
> Command-line args > env vars > Java system props > Spring Cloud Config > application.yml. Most-specific source wins.

**Q7. How would you change a log level on a running pod?**
> Two options:
> 1. **Actuator `/loggers`** endpoint: `POST /actuator/loggers/com.evernorth.csp` with `{"configuredLevel":"DEBUG"}` — changes immediately without Config Server.
> 2. **Spring Cloud Config**: update the YAML in Git, POST `/actuator/refresh` (or `/bus-refresh` for all replicas).

**Q8. Pros and cons of Spring Cloud Config vs K8s ConfigMaps?**
> SCC pros: Git history, works across K8s/non-K8s, refresh without restart.
> SCC cons: extra service to operate, latency on startup, requires bus for distributed refresh.
> ConfigMap pros: K8s-native, simple, no extra service.
> ConfigMap cons: tied to K8s, less audit trail, requires pod restart on change (without sidecars).
