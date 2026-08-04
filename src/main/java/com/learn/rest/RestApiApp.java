package com.learn.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

/*
 * Bootstrap for Topic 02 exercises.
 *
 * scanBasePackages limits the scan to com.learn.rest so we don't pull
 * in the rewards app or other learn/* exercises.
 *
 * exclude DataSource/Hibernate auto-configs since this exercise has no
 * persistence — pure HTTP. Without exclusion, Boot would try to set up
 * H2 + Hibernate (the rewards app's existing config).
 *
 * server.port=8081 keeps us off the rewards app's default 8080.
 */
@SpringBootApplication(
    scanBasePackages = "com.learn.rest",
    exclude = { DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class }
)
public class RestApiApp {

    public static void main(String[] args) {
        System.setProperty("server.port", "8081");
        SpringApplication.run(RestApiApp.class, args);
    }
}
