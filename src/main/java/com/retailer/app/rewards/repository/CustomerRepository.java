package com.retailer.app.rewards.repository;

import com.retailer.app.rewards.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByName(String name);
    boolean existsById(Long id);

}
