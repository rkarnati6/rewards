package com.learn.transactions.propagation;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity @Table(name = "order_rows")
public class OrderRow {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String description;
    protected OrderRow() {}
    public OrderRow(String d) { this.description = d; }
    public Long getId() { return id; }
    public String getDescription() { return description; }
}
