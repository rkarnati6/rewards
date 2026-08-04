package com.learn.spring.boot.lifecycle;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/*
 * Bootstrap for Exercise 6 — DO NOT EDIT.
 *
 * Note we use try-with-resources on the context. When the try block
 * exits, ctx.close() runs, which triggers @PreDestroy on every bean.
 * If we just let main() return without close(), @PreDestroy might not
 * fire because the JVM exits abruptly — that's a real production gotcha
 * (always call ctx.close(), or register a shutdown hook).
 */
@Configuration
@ComponentScan
public class LifecycleApp {

    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(LifecycleApp.class)) {
            ConnectionPool pool = ctx.getBean(ConnectionPool.class);
            System.out.println("running... (pool has "
                    + pool.getOpenConnections() + " connections)");
        }
        // ctx.close() fires here → @PreDestroy runs on every bean
    }
}
