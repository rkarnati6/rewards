package com.learn.spring.boot.conditional;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/*
 * Bootstrap for Exercise 9 — DO NOT EDIT.
 *
 * Toggle the value of "featureNew" below to "true" or "false" and re-run
 * to see the conditional bean wiring change. Output should be:
 *
 *   featureNew = "true"     → [NewHandler] handling request the new way
 *   featureNew = "false"    → [LegacyHandler] handling request the legacy way
 *   featureNew = ""         → [LegacyHandler] (matchIfMissing kicks in)
 *
 * Why setProperty BEFORE refresh:
 *   @ConditionalOnProperty is evaluated when the context is built.
 *   System properties become available to the Spring Environment, so
 *   setting it before refresh() is enough — no application.properties
 *   file needed for this demo.
 */
@Configuration
@ComponentScan
public class ConditionalApp {

    public static void main(String[] args) {
        String featureNew = "false";   // try "false" or "" too

        if (!featureNew.isEmpty()) {
            System.setProperty("feature.new", featureNew);
        }

        try (var ctx = new AnnotationConfigApplicationContext(ConditionalApp.class)) {
            RequestHandler handler = ctx.getBean(RequestHandler.class);
            System.out.println(handler.handle());
        } finally {
            System.clearProperty("feature.new");
        }
    }
}
