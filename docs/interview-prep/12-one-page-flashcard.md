# Panel Flashcard — All Topics, Dedup'd

**SPRING CORE**

1. **Constructor vs field injection:** testability (new with mock), immutability with final, circular dep fails fast at startup.
2. **Bean lifecycle:** instantiate → populate → aware callbacks → BPP-before → @PostConstruct → afterPropertiesSet → BPP-after (AOP proxies wrap here) → ready; shutdown @PreDestroy → DisposableBean.
3. **@Component vs @Bean:** @Component class-level auto-scan for own classes; @Bean method-level in @Configuration for third-party or conditional creation.
4. **Circular deps:** 3-tier singleton cache resolves field/setter; constructor-on-both-sides fails with BeanCurrentlyInCreationException; fix order — (1) refactor / extract third bean, (2) ApplicationEventPublisher for one-way notification, (3) setter on one side, (4) @Lazy last resort.
5. **@Component/@Service/@Repository/@Controller/@RestController:** all @Component under hood; @Service is semantic-only (NOT transactional); @Repository adds JPA exception translation to DataAccessException; @Controller returns view name; @RestController = @Controller + @ResponseBody (serialized via HttpMessageConverter).
6. **@SpringBootApplication anatomy:** = @SpringBootConfiguration + @EnableAutoConfiguration + @ComponentScan (no basePackages → defaults to annotated class's package + sub-packages).
7. **@SpringBootApplication in sub-package:** beans in sibling packages aren't found → NoSuchBeanDefinitionException; fix — move main class to root, set scanBasePackages = "com.example", or @ComponentScan(basePackageClasses).
8. **@Transactional fails to roll back:** (1) self-invocation bypasses proxy; (2) checked exception commits — use rollbackFor=Exception.class; (3) non-public method silently ignored; (4) try/catch swallows exception → normal return → commit; (5) wrong PlatformTransactionManager with multi-datasource.

**SPRING BOOT**

9. **Spring vs Spring Boot:** Spring = framework (IoC, MVC, JDBC, security); Boot = Spring + auto-config + starters + embedded server (fat JAR) + application.properties + Actuator. "Spring + sane defaults + a fat-jar runner."
10. **Adding Boot starter to existing Spring app:** jars alone don't activate Boot — also need @SpringBootApplication + SpringApplication.run(); then Boot auto-configures DispatcherServlet, registers HttpMessageConverters, scans @RestControllers, starts Tomcat on 8080.
11. **@EnableAutoConfiguration:** AutoConfigurationImportSelector reads META-INF/spring/...AutoConfiguration.imports (pre-2.7: spring.factories); each candidate gated by @Conditional\* (OnClass, OnMissingBean, OnProperty); your @Beans always win via @ConditionalOnMissingBean; debug=true or /actuator/conditions to inspect.
12. **Profile precedence:** command-line > env vars > JVM props > application-{profile}.yml > application.yml.
13. **@ConditionalOnMissingBean vs @ConditionalOnBean:** OnMissingBean fires when no such bean (Boot defaults); OnBean fires when bean exists (chain deps); OnBean is order-sensitive, may need @AutoConfigureAfter.
14. **spring-boot-starter-web:** spring-web + spring-webmvc + embedded Tomcat + Jackson + Boot infra; BOM pins compatible versions; starters swappable (exclude tomcat, pull jetty).
15. **Change log level without editing properties:** CLI --logging.level.com.foo=DEBUG, env LOGGING_LEVEL_COM_FOO=DEBUG, -Dlogging.level..., SPRING_APPLICATION_JSON, or runtime POST /actuator/loggers/{name}; precedence: CLI > env > JVM > properties.
16. **Actuator:** expose health/info/liveness/readiness; never env/configprops/heapdump/beans/mappings/httpexchanges/shutdown; separate management port + Spring Security + show-details: when-authorized.

**REST**

17. **Path vs query parameters:** path = identity (/customers/{id}) and hierarchy; query = filter/sort/paginate (?status=active&page=2); rule — if removing the value still gives a valid URL, it's a query param.
18. **Idempotency:** safe (no state change) = GET/HEAD/OPTIONS; idempotent (repeat = once) = GET/HEAD/OPTIONS/PUT/DELETE; POST neither, PATCH depends; matters for retry safety; POST uses Idempotency-Key header.
19. **Exception handling:** @RestControllerAdvice global = @ControllerAdvice + @ResponseBody; @Valid body → MethodArgumentNotValidException 400; @Validated class + param → ConstraintViolationException 400; business → 404/409/422; Exception.class last + log + ProblemDetail (RFC 7807) with traceId; controller-local wins over global.
20. **@Valid vs @Validated:** @Valid is Jakarta on body/fields no groups; @Validated is Spring on class to enable @RequestParam/@PathVariable constraints + supports groups; throws different exceptions.
21. **API versioning:** URI / header / media-type / query (avoid); URI wins (visible, gateway-friendly, cacheable); bump only on remove/rename/type/restructure (adding fields NOT breaking); deprecate with Sunset + Deprecation headers, 6-month window.
22. **Pagination:** default offset with Spring Data Pageable returning Page\<T\>; switch to cursor for large/real-time data; cursor uses indexed WHERE on tuple (timestamp, id); cap max page size.
23. **Concurrent updates:** optimistic locking with @Version → OptimisticLockException; HTTP ETag on GET + If-Match on PUT → 412 Precondition Failed; pessimistic for high-contention; synchronized is WRONG across pods.

**CORE JAVA**

24. **HashMap internals:** array of nodes, cap 16, load 0.75; bucket = hash & (cap-1) after spread h^(h>>>16); Java 8 converts bucket > 8 entries to Red-Black tree → O(log n); doubles + rehashes when size > cap × load.
25. **equals/hashCode contract:** equal objects MUST have equal hashCodes; reverse not required; override equals without hashCode = silent HashMap data loss; records give both free.
26. **ConcurrentHashMap vs synchronizedMap vs Hashtable:** Hashtable legacy single lock; synchronizedMap single lock around HashMap; ConcurrentHashMap (Java 8) uses CAS + per-bin sync, lock-free reads, weakly consistent iterators, no null keys/values.
27. **volatile vs synchronized vs AtomicInteger:** volatile = visibility NOT atomicity (counter++ still races); AtomicInteger = CAS lock-free single-var atomic; synchronized = mutex + visibility for multi-field updates.
28. **Checked vs unchecked:** checked = Exception subclass, compiler enforces, recoverable conditions; unchecked = RuntimeException, programmer errors; modern Java leans unchecked; Spring @Repository translates SQLException → DataAccessException; try-with-resources for AutoCloseable.

**@Transactional PROPAGATION (all 7 modes)**

29. **REQUIRED (default):** join existing tx if active, else start new; caller + callee share one rollback boundary — any exception rolls back everything.
30. **REQUIRES_NEW:** always suspend the outer tx and start a brand-new independent one; inner rollback does NOT affect outer; use for "must commit regardless" like audit logs.
31. **NESTED:** runs inside the outer tx using a JDBC savepoint; inner rollback rolls back to the savepoint only, outer can still commit; rare — requires a savepoint-capable tx manager.
32. **MANDATORY:** must be called inside an existing tx — throws IllegalTransactionStateException if none active; enforces "caller must own a tx."
33. **NEVER:** must NOT be called inside a tx — throws if one is active; for code that must be non-transactional.
34. **SUPPORTS:** join existing tx if active, else run non-transactionally; read-only helpers that don't care.
35. **NOT_SUPPORTED:** always suspend the outer tx and run without one; for long-running or non-DB work you don't want holding a tx open.

**QUICK-FIRE FOLLOW-UPS**

36. **Postgres default isolation:** READ_COMMITTED. MySQL default: REPEATABLE_READ.
37. **Why this.method() skips @Transactional:** AOP is proxy-based; `this` is the target instance, not the proxy.
38. **N+1 query:** loading N parents triggers N child queries; fix with JOIN FETCH or @EntityGraph.
39. **CORS + credentials:** `Access-Control-Allow-Origin: *` with `allowCredentials: true` is invalid — browser rejects; must list explicit origins.
40. **JWT stateless auth + CSRF:** not needed — CSRF is for cookie-based browser auth; Bearer header isn't auto-attached.

**RESUME-BULLET DEFENSE**

41. **MongoDB:** Okta SSO user profiles stored in Mongo collection; Spring Data MongoRepository powered resource-server token validation; flexible evolving profile schema, fast key-based lookup, no joins needed; React/Redux side of that bullet was minor — main contribution was backend integration.

---

**Three sentences before walking in:** (1) HashMap = array of nodes, Java 8 tree-bucket at >8 entries, O(log n). (2) volatile = visibility only, AtomicInteger = CAS atomic, synchronized = mutex + visibility. (3) @Service is decoration, @Transactional is behavior — never conflate.

**30-second open if asked "what do you know?":** "Spring Boot wraps Spring with auto-configuration, starters, and an embedded server. I use @RestController for REST endpoints, @RestControllerAdvice with ProblemDetail for global exception handling, @Transactional for transactional boundaries, @EntityGraph or JOIN FETCH to avoid N+1. For auth I've used Spring Security's resource server with OAuth2/JWT — most recently as part of the Okta migration across our microservices."

**Recovery phrases when stuck:** "I haven't worked with that specific feature, but my understanding is..." / "I don't know that one cold, but I'd approach it by..."
