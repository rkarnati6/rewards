package com.learn.jdbc;

import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

/*
 * Bootstrap for Topic 07 — DO NOT EDIT.
 *
 * Builds a fresh in-memory H2, creates the products table, then
 * exercises the DAO. Excludes JPA auto-config so we're pure JDBC.
 */
@SpringBootApplication(
    scanBasePackages = "com.learn.jdbc",
    exclude = HibernateJpaAutoConfiguration.class
)
public class JdbcApp implements CommandLineRunner {

    private final ProductDao dao;

    public JdbcApp(ProductDao dao) { this.dao = dao; }

    @Bean
    public DataSource learnJdbcDataSource() {
        return new EmbeddedDatabaseBuilder()
                .generateUniqueName(true)
                .setType(EmbeddedDatabaseType.H2)
                .addScript("classpath:learn-jdbc-schema.sql")
                .build();
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource ds) {
        return new JdbcTemplate(ds);
    }

    @Override
    public void run(String... args) {
        int inserted = 0;
        inserted += dao.insert("Hammer", 1999, 5);
        inserted += dao.insert("Drill",  4999, 1);
        inserted += dao.insert("Saw",    3999, 0);
        System.out.println("Inserted " + inserted + " products");

        var p = dao.findById(1);
        System.out.println("Find by id 1: " + p.name() + " (" + p.priceCents() + "c)");

        System.out.println("All in-stock products: "
                + dao.findInStock().stream().map(ProductDao.Product::name).toList());
        System.out.println("Total value of inventory: " + dao.totalInventoryValue() + " cents");

        int updated = dao.setStock(2, 0);
        System.out.println("Updated " + updated + " row(s) — set Drill to 0 stock");
        System.out.println("After update, in-stock: "
                + dao.findInStock().stream().map(ProductDao.Product::name).toList());
    }

    public static void main(String[] args) {
        System.setProperty("spring.main.web-application-type", "none");
        SpringApplication.run(JdbcApp.class, args);
    }
}
