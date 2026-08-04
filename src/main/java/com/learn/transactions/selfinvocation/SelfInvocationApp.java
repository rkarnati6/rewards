package com.learn.transactions.selfinvocation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/*
 * Bootstrap for Exercise 4.1 — DO NOT EDIT.
 *
 * Uses @SpringBootApplication so we get the JPA auto-config (H2,
 * EntityManager, transaction manager) for free. Limits the scan
 * to this package so we don't pick up the rewards app's beans.
 */
@SpringBootApplication(scanBasePackages = "com.learn.transactions.selfinvocation")
@EntityScan(basePackages = "com.learn.transactions.selfinvocation")
@EnableJpaRepositories(basePackages = "com.learn.transactions.selfinvocation")
public class SelfInvocationApp {

    public static void main(String[] args) {
        var ctx = SpringApplication.run(SelfInvocationApp.class, args);

        MyService service = ctx.getBean(MyService.class);
        LogEntryRepository repo = ctx.getBean(LogEntryRepository.class);

        // --- Broken: this.inner() bypasses proxy ---
        service.outerBroken();
        System.out.println("count after broken call: " + repo.count());

        // --- Fixed: self.inner() goes through proxy ---
        service.outerFixed();
        System.out.println("count after fixed call:   " + repo.count());

        ctx.close();
    }
}
