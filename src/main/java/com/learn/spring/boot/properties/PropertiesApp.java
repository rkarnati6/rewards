package com.learn.spring.boot.properties;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/*
 * Bootstrap for Exercise 7 — DO NOT EDIT.
 *
 * Three things wired up here:
 *
 *   @PropertySource → loads classpath:learn/email.properties into the
 *                     environment so the placeholders can be resolved.
 *
 *   @ComponentScan  → finds @Component classes in this package
 *                     (EmailNotifier).
 *
 *   @EnableConfigurationProperties(EmailSettings.class)
 *                   → activates the EmailSettings @ConfigurationProperties
 *                     binding and registers it as a bean.
 */
@Configuration
@ComponentScan
@PropertySource("classpath:learn/email.properties")
@EnableConfigurationProperties(EmailSettings.class)
public class PropertiesApp {

    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(PropertiesApp.class)) {
            ctx.getBean(EmailNotifier.class).printSummary();
        }
    }
}
