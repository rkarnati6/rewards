package com.learn.transactions.propagation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.learn.transactions.propagation")
@EntityScan(basePackages = "com.learn.transactions.propagation")
@EnableJpaRepositories(basePackages = "com.learn.transactions.propagation")
public class PropagationApp {

    public static void main(String[] args) {
        var ctx = SpringApplication.run(PropagationApp.class, args);
        var service = ctx.getBean(OrderService.class);
        var orders = ctx.getBean(OrderRepository.class);
        var audits = ctx.getBean(AuditRepository.class);

        try { service.placeOrderAndFail("WIDGET-1"); }
        catch (RuntimeException e) { System.out.println("[main] caught: " + e.getMessage()); }

        System.out.println("[main] order count after rollback: " + orders.count());
        System.out.println("[main] audit count after rollback: " + audits.count());

        ctx.close();
    }
}
