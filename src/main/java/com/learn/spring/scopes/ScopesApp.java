package com.learn.spring.scopes;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/*
 * Bootstrap for Exercise 5 — DO NOT EDIT.
 *
 * Demonstrates scope behavior by:
 *   - Looking up SingletonCounter TWICE, calling next() twice each time.
 *     Same instance both lookups → count keeps climbing.
 *   - Looking up PrototypeCounter TWICE, calling next() twice each time.
 *     Fresh instance per lookup → count resets between lookups.
 */
@Configuration
@ComponentScan
public class ScopesApp {

    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(ScopesApp.class)) {

            SingletonCounter singletonA = ctx.getBean(SingletonCounter.class);
            System.out.println("SingletonCounter: " + singletonA.next());
            System.out.println("SingletonCounter: " + singletonA.next());

            SingletonCounter singletonB = ctx.getBean(SingletonCounter.class);
            System.out.println("SingletonCounter: " + singletonB.next());
            System.out.println("SingletonCounter: " + singletonB.next());

            System.out.println();

            PrototypeCounter protoA = ctx.getBean(PrototypeCounter.class);
            System.out.println("PrototypeCounter: " + protoA.next());
            System.out.println("PrototypeCounter: " + protoA.next());

            PrototypeCounter protoB = ctx.getBean(PrototypeCounter.class);
            System.out.println("PrototypeCounter: " + protoB.next());
            System.out.println("PrototypeCounter: " + protoB.next());
        }
    }
}
