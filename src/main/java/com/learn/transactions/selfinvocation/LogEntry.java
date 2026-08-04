package com.learn.transactions.selfinvocation;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/*
 * Simple JPA entity used by Exercise 4.1. Already complete.
 * Schema is created by Hibernate's create-drop on H2 startup.
 */
@Entity
@Table(name = "self_inv_log")
public class LogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    protected LogEntry() {}
    public LogEntry(String message) { this.message = message; }
    public Long getId() { return id; }
    public String getMessage() { return message; }
}
