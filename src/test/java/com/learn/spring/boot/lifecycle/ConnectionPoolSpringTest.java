package com.learn.spring.boot.lifecycle;

/*
 * TEST 6 — Spring test for @PostConstruct and @PreDestroy
 * =====================================================================
 *
 * GOAL
 *   Verify that the bean's @PostConstruct ran (openConnections = 5)
 *   by the time the context is loaded.
 *
 *   Verifying @PreDestroy in a unit test is awkward because the test
 *   class normally runs INSIDE a context that hasn't been closed yet.
 *   So we focus on @PostConstruct here. (We could programmatically
 *   build/close a context to assert @PreDestroy — see the BONUS test.)
 *
 * WHAT TO TYPE
 *   1. Class-level: @SpringJUnitConfig(LifecycleApp.class)
 *
 *   2. @Autowired field:
 *        @Autowired
 *        ConnectionPool pool;
 *
 *   3. Test method:
 *
 *        @Test
 *        void postConstruct_runsBeforeAccess() {
 *            assertThat(pool.getOpenConnections()).isEqualTo(5);
 *        }
 *
 *   The fact that this assertion passes proves @PostConstruct ran
 *   before our test method executed.
 *
 *
 *   BONUS — programmatically verify @PreDestroy:
 *
 *        @Test
 *        void preDestroy_runsOnContextClose() {
 *            ConnectionPool poolRef;
 *            try (var ctx = new AnnotationConfigApplicationContext(LifecycleApp.class)) {
 *                poolRef = ctx.getBean(ConnectionPool.class);
 *                assertThat(poolRef.getOpenConnections()).isEqualTo(5);
 *            }
 *            // After ctx.close(), @PreDestroy ran → openConnections reset to 0
 *            assertThat(poolRef.getOpenConnections()).isEqualTo(0);
 *        }
 *      Import: import org.springframework.context.annotation.AnnotationConfigApplicationContext;
 *
 * IMPORTS YOU'LL NEED
 *   - import org.junit.jupiter.api.Test;
 *   - import org.springframework.beans.factory.annotation.Autowired;
 *   - import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
 *   - import static org.assertj.core.api.Assertions.assertThat;
 *
 * BREAK IT
 *   - Comment out @PostConstruct in ConnectionPool → test fails:
 *     expected 5 but was -1 (or 0). Read the AssertJ diff.
 *   - Comment out @PreDestroy → bonus test fails: expected 0 but was 5.
 * =====================================================================
 */
class ConnectionPoolSpringTest {

    // TODO: @SpringJUnitConfig(LifecycleApp.class) at class level,
    //       @Autowired ConnectionPool pool, and the @Test method.
}
