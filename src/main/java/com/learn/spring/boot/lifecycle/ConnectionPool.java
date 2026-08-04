package com.learn.spring.boot.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/*
 * EXERCISE 6 — Bean lifecycle: @PostConstruct and @PreDestroy
 * =====================================================================
 *
 * GOAL
 *   Hook into Spring's bean lifecycle so we can run setup AFTER the
 *   bean is fully constructed and dependencies injected, and cleanup
 *   right BEFORE the context shuts down.
 *
 * WHAT TO TYPE
 *
 *   1. Above the class, add @Component.
 *      Import: import org.springframework.stereotype.Component;
 *
 *   2. Add a private int field:
 *        private int openConnections = 0;
 *
 *   3. Add an init() method annotated @PostConstruct:
 *        @PostConstruct
 *        public void init() {
 *            this.openConnections = 5;
 *            System.out.println("[ConnectionPool] @PostConstruct — opening "
 *                    + openConnections + " connections");
 *        }
 *      Import: import jakarta.annotation.PostConstruct;
 *      (NOT javax.annotation — Spring Boot 3 uses jakarta.* everywhere)
 *
 *   4. Add a cleanup() method annotated @PreDestroy:
 *        @PreDestroy
 *        public void cleanup() {
 *            System.out.println("[ConnectionPool] @PreDestroy  — closing "
 *                    + openConnections + " connections");
 *            this.openConnections = 0;
 *        }
 *      Import: import jakarta.annotation.PreDestroy;
 *
 *   5. Add a getter for tests/debugging:
 *        public int getOpenConnections() { return openConnections; }
 *
 * WHY THIS MATTERS
 *   - The constructor runs BEFORE @Autowired fields are populated. So
 *     setup that depends on injected collaborators must happen in
 *     @PostConstruct, not the constructor.
 *   - @PreDestroy is your last chance to release resources (DB pools,
 *     thread pools, file handles) gracefully.
 *   - Spring achieves this via BeanPostProcessor — the same plumbing
 *     that creates @Transactional / @Async proxies. Worth knowing.
 *
 * VERIFY
 *   Run LifecycleApp. Expected console output:
 *     [ConnectionPool] @PostConstruct — opening 5 connections
 *     running...
 *     [ConnectionPool] @PreDestroy  — closing 5 connections
 *
 * BREAK IT
 *   - Comment out @PostConstruct → "opening 5 connections" never prints.
 *   - Move the init logic into the constructor → it runs at the wrong
 *     time, before Spring is finished. (For this exercise it works
 *     because there are no dependencies, but in real services with
 *     injected collaborators it would be too early.)
 * =====================================================================
 */
@Component
public class ConnectionPool {

    private int openConnections = 0;
    @PostConstruct
    public void init() {
        this.openConnections = 5;
        System.out.println("[ConnectionPool] @PostConstruct — opening "
                          + openConnections + " connections");
    }

    @PreDestroy
    public void cleanUP() {
        System.out.println("[ConnectionPool] @PostConstruct — opening "
                                   + openConnections + " connections");
        this.openConnections = 0;
    }

    public int getOpenConnections() {
        // TODO: replace once you've added the field and lifecycle methods
        return openConnections;
    }
}
