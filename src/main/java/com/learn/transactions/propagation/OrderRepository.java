package com.learn.transactions.propagation;

import org.springframework.data.jpa.repository.JpaRepository;
public interface OrderRepository extends JpaRepository<OrderRow, Long> { }
