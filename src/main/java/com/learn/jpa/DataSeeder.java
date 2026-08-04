package com.learn.jpa;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/* Already complete — seeds 2 authors and 4 books on startup. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final AuthorRepository authors;
    private final BookRepository books;

    public DataSeeder(AuthorRepository authors, BookRepository books) {
        this.authors = authors;
        this.books = books;
    }

    @Override
    public void run(String... args) {
        Author rod   = authors.save(new Author("Rod Johnson"));
        Author craig = authors.save(new Author("Craig Walls"));
        books.save(new Book("Expert One-on-One J2EE",          2002, rod));
        books.save(new Book("Spring in Action",                2014, craig));
        books.save(new Book("Spring Boot in Action",           2016, craig));
        books.save(new Book("Spring Microservices in Action",  2017, craig));
    }
}
