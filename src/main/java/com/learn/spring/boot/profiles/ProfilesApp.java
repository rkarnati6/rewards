package com.learn.spring.boot.profiles;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/*
 * Bootstrap for Exercise 8 — DO NOT EDIT.
 *
 * To experiment with profiles, change the activeProfile string below
 * (or pass a different value to System.setProperty before run).
 *
 * Try each value:
 *   "dev"  → DevGreeting registered  → "Hello from DEV environment!"
 *   "prod" → ProdGreeting registered → "Hello from PROD environment!"
 *   ""     → neither bean registered → NoSuchBeanDefinitionException
 *
 * Note we use the manual builder pattern (rather than the constructor
 * that takes a class) so we can call setActiveProfiles BEFORE refresh.
 */
@Configuration
@ComponentScan
public class ProfilesApp {

    public static void main(String[] args) {
        String activeProfile = "dev";   // change to "prod" or "" to experiment

        var ctx = new AnnotationConfigApplicationContext();
        ctx.getEnvironment().setActiveProfiles(activeProfile);
        ctx.register(ProfilesApp.class);
        ctx.refresh();

        try (ctx) {
            Greeting greeting = ctx.getBean(Greeting.class);
            System.out.println(greeting.message());
        }
    }
}
