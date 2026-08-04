package com.retailer.app.rewards.repository;

import com.retailer.app.rewards.entity.Transaction;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCustomerIdOrderByDateAsc(Long customerId);

    List<Transaction> findByCustomerIdAndDateBetween(Long customerId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.customer ORDER BY t.customer.id, t.date")
    List<Transaction> findAllWithCustomer();

    List<Transaction> findAllByCustomerId(Long customerId);

}
