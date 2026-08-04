package com.learn.transactions.propagation;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity @Table(name = "audit_entries")
public class AuditEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String message;
    protected AuditEntry() {}
    public AuditEntry(String m) { this.message = m; }
    public Long getId() { return id; }
    public String getMessage() { return message; }
}
