package com.learn.spring.config;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/*
 * Bootstrap for Exercise 4 — DO NOT EDIT.
 *
 * Note: this class is itself @Configuration + @ComponentScan, which
 * picks up AppConfig (also @Configuration) AND Caller (@Component).
 * Both work in the same context.
 */
@Configuration
@ComponentScan
public class BeanMethodsApp {

    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(BeanMethodsApp.class)) {
            ctx.getBean(Caller.class).makeRequest();
        }
    }
}
