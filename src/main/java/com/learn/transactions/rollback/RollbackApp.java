package com.learn.transactions.rollback;

import java.io.IOException;
import java.math.BigDecimal;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/* Bootstrap for Exercise 4.2 — DO NOT EDIT. */
@SpringBootApplication(scanBasePackages = "com.learn.transactions.rollback")
@EntityScan(basePackages = "com.learn.transactions.rollback")
@EnableJpaRepositories(basePackages = "com.learn.transactions.rollback")
public class RollbackApp {

    public static void main(String[] args) throws Exception {
        var ctx = SpringApplication.run(RollbackApp.class, args);
        var service = ctx.getBean(PaymentService.class);
        var repo = ctx.getBean(PaymentRepository.class);

        // 1. checked exception, default rules → COMMITS (surprising!)
        try { service.chargeBroken(new BigDecimal("100")); }
        catch (IOException e) { System.out.println("[main] caught: " + e.getMessage()); }
        System.out.println("[main] count after chargeBroken (checked, default): " + repo.count());
        System.out.println();

        // 2. RuntimeException, default rules → rolls back
        try { service.chargeRuntime(new BigDecimal("200")); }
        catch (RuntimeException e) { System.out.println("[main] caught: " + e.getMessage()); }
        System.out.println("[main] count after chargeRuntime:                   " + repo.count());
        System.out.println();

        // 3. checked exception WITH rollbackFor=Exception.class → rolls back
        try { service.chargeFixed(new BigDecimal("300")); }
        catch (IOException e) { System.out.println("[main] caught: " + e.getMessage()); }
        System.out.println("[main] count after chargeFixed (rollbackFor=Exception): " + repo.count());

        ctx.close();
    }
}
