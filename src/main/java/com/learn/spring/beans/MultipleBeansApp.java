package com.learn.spring.beans;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/*
 * Bootstrap for Exercise 3 — DO NOT EDIT.
 */
@Configuration
@ComponentScan
public class MultipleBeansApp {

    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(MultipleBeansApp.class)) {
            ctx.getBean(CheckoutService.class).runDemo();
        }
    }
}
