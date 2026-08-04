package com.learn.jpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.learn.jpa")
@EntityScan(basePackages = "com.learn.jpa")
@EnableJpaRepositories(basePackages = "com.learn.jpa")
public class JpaApp {

    public static void main(String[] args) {
        var ctx = SpringApplication.run(JpaApp.class, args);
        var books = ctx.getBean(BookRepository.class);

        // Pagination works immediately — JpaRepository provides findAll(Pageable).
        var page = books.findAll(PageRequest.of(0, 2, Sort.by("year")));
        System.out.println("[5] Page 0/" + page.getTotalPages()
                + " (size 2) -> " + page.getNumberOfElements() + " books, total "
                + page.getTotalElements() + " across " + page.getTotalPages() + " pages");

        // After you add the custom methods to BookRepository, uncomment these:
        //
        // System.out.println("[1] findByTitleContaining(\"Spring\") -> "
        //         + books.findByTitleContaining("Spring").size() + " books");
        // System.out.println("[2] countByAuthorName(\"Rod Johnson\") -> "
        //         + books.countByAuthorName("Rod Johnson"));
        // System.out.println("[3] @Query JPQL find all with author -> "
        //         + books.findAllWithAuthor().size() + " books");
        // var recent = books.findByYearGreaterThan(2010);
        // System.out.println("[4] @EntityGraph fetch -> " + recent.size()
        //         + " books with author eagerly loaded");
        // recent.forEach(b -> System.out.println("    " + b.getTitle()
        //         + " by " + b.getAuthor().getName()));

        ctx.close();
    }
}
