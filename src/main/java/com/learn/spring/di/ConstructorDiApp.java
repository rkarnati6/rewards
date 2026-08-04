package com.learn.spring.di;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/*
 * Bootstrap for Exercise 2 — DO NOT EDIT.
 */
@Configuration
@ComponentScan
public class ConstructorDiApp {

    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(ConstructorDiApp.class)) {
            NotificationService svc = ctx.getBean(NotificationService.class);
            svc.notifyUser("hello world");
        }
    }
}
