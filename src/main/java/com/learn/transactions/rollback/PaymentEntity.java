package com.learn.transactions.rollback;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/* Already complete. */
@Entity
@Table(name = "payments")
public class PaymentEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal amount;

    protected PaymentEntity() {}
    public PaymentEntity(BigDecimal amount) { this.amount = amount; }
    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
}
