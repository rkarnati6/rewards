# Self-Introduction — 3 to 5 Minute Script

I have been working with Java/J2EE technologies for about 12 years.

If we take n-tier architecture, in the presentation tier, I have experience with various view technologies such as React 18 with Redux for state management, React Router for SPA navigation, and Material-UI for responsive design. I've also worked with Angular, jQuery, HTML, and Bootstrap on earlier projects.

In the web tier, I've worked with different MVC frameworks like Spring MVC and Spring Boot 3 on Java 17. I've built REST controllers using @RestController, used DTOs and Bean Validation for request payloads, and handled errors as RFC 7807 ProblemDetail responses through @RestControllerAdvice.

In the service tier, I've utilized frameworks like Spring Core, Spring AOP, Spring Security, and JMS. I've also used Resilience4j for fault tolerance — configuring circuit breakers and retry patterns when calling slow downstream services. Where parallelism makes sense, I use CompletableFuture to fan out calls in parallel and reduce overall latency.

In the persistence tier, I have experience with ORM and data-access frameworks like Spring JDBC, Spring Data JPA, and Hibernate. I've also worked with Spring Data MongoDB using MongoTemplate for complex aggregation queries and custom repository implementations.

I have experience working with different databases including Oracle, MySQL, PostgreSQL, and MongoDB.

Also I used some unit test frameworks like JUnit 5 and Mockito, along with Spring Boot's testing slices like @SpringBootTest, @WebMvcTest, and @DataMongoTest. On my current project we maintain 90%+ code coverage.

In addition to these core technologies, I have also worked with various build tools such as Maven and Jenkins, and DevOps tools like OpenShift for containerization, ArgoCD with a GitOps workflow, GitHub Actions for CI/CD pipelines, and Splunk and Dynatrace for monitoring. I've used Spring Cloud Config for externalized property management and OpenShift secrets for secure credential storage.

I have experience with different project methodologies including Waterfall and Agile. Additionally, I've worked with different version control systems, such as Subversion and Git.

Currently, I am working as a Senior Software Engineering Advisor at Evernorth in St. Louis, on a Customer Support Portal project.

In this project, I've implemented the UI using React 18, Redux, React Router, and Material-UI, and optimized the UI performance by about 30% through code-splitting, lazy loading, and memoization. I've also developed RESTful APIs using Spring Boot 3 — I migrated the legacy JAX-RS REST controllers to a Spring Boot @RestController architecture and engineered around eight RESTful microservice APIs on Java 17 with DTOs and Bean Validation. For data, I've used MongoDB with Spring Data MongoDB for flexible document storage of customer data, support tickets, and interaction logs.

One of the bigger pieces of work I did was an Okta SSO migration across 30+ microservices, spanning both the CSP Portal and the Admin Portal. I coordinated with onshore and offshore teams and the repo owners to validate the OAuth 2.0 and JWT authentication flows, group permissions, and route authorization across all environments before the production rollout. I also built the Admin Portal user-provisioning feature with role-based access control for creating new users with different roles.

I also designed and implemented the California Privacy Act compliance feature, which involved bridging the legacy mainframe DataPower service with our new Spring Boot services, and I migrated the Transfer Mail History feature from the legacy portal to the new React and Spring Boot tech stack.

Throughout the project, we have extensively used the Spring framework across all layers. We followed two-week sprints and we have a planning session and retrospective meeting in each sprint.
