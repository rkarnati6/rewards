package com.learn.jpa;

import jakarta.persistence.*;

@Entity @Table(name = "jpa_books")
public class Book {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private int    year;

    /* LAZY override — by default @ManyToOne is EAGER, which is a common
       N+1 source. Always set it LAZY explicitly in real code. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    protected Book() {}
    public Book(String title, int year, Author author) {
        this.title = title; this.year = year; this.author = author;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public Author getAuthor() { return author; }
}
