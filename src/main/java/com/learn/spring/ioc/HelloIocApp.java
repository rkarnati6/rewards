package com.learn.spring.ioc;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/*
 * Bootstrap for Exercise 1 — DO NOT EDIT.
 *
 * @Configuration   → marks this class as a config source for Spring
 * @ComponentScan   → with no args, scans this class's package only
 *                    (com.learn.spring.ioc) — keeps each exercise isolated.
 *
 * AnnotationConfigApplicationContext bootstraps a tiny Spring container
 * (no Spring Boot, no auto-config — just plain core).
 */
@Configuration
@ComponentScan
public class HelloIocApp {

    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(HelloIocApp.class)) {

            System.out.println( ctx.getBean(Greeter.class).hello());
        }

    }
}
