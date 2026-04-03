package com.retailer.app.rewards.config;

import com.retailer.app.rewards.entity.Customer;
import com.retailer.app.rewards.entity.Transaction;
import com.retailer.app.rewards.repository.CustomerRepository;
import com.retailer.app.rewards.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    public DataLoader(CustomerRepository customerRepository, TransactionRepository transactionRepository) {
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public void run(String... args) {
        Customer alice = customerRepository.save(new Customer("Alice Johnson"));
        Customer bob = customerRepository.save(new Customer("Bob Smith"));
        Customer carol = customerRepository.save(new Customer("Carol Davis"));

        // Alice: Jan $120 (90pts), Jan $75 (25pts), Feb $200 (250pts), Mar $50 (0pts), Mar $110 (70pts) 50 + 200
        transactionRepository.save(new Transaction(alice, new BigDecimal("120.00"), LocalDate.of(2026, 1, 15)));
        transactionRepository.save(new Transaction(alice, new BigDecimal("75.00"), LocalDate.of(2026, 1, 28)));
        transactionRepository.save(new Transaction(alice, new BigDecimal("200.00"), LocalDate.of(2026, 2, 10)));
        transactionRepository.save(new Transaction(alice, new BigDecimal("50.00"), LocalDate.of(2026, 3, 5)));
        transactionRepository.save(new Transaction(alice, new BigDecimal("110.00"), LocalDate.of(2026, 3, 20)));

        // Bob: Jan $40 (0pts), Feb $150 (150pts), Feb $90 (40pts), Mar $300 (450pts)
        transactionRepository.save(new Transaction(bob, new BigDecimal("40.00"), LocalDate.of(2026, 1, 5)));
        transactionRepository.save(new Transaction(bob, new BigDecimal("150.00"), LocalDate.of(2026, 2, 14)));
        transactionRepository.save(new Transaction(bob, new BigDecimal("90.00"), LocalDate.of(2026, 2, 22)));
        transactionRepository.save(new Transaction(bob, new BigDecimal("300.00"), LocalDate.of(2026, 3, 1)));

        // Carol: Jan $60 (10pts), Jan $101 (52pts), Feb $49 (0pts), Mar $175 (200pts), Mar $65 (15pts)
        transactionRepository.save(new Transaction(carol, new BigDecimal("60.00"), LocalDate.of(2026, 1, 10)));
        transactionRepository.save(new Transaction(carol, new BigDecimal("101.00"), LocalDate.of(2026, 1, 25)));
        transactionRepository.save(new Transaction(carol, new BigDecimal("49.00"), LocalDate.of(2026, 2, 8)));
        transactionRepository.save(new Transaction(carol, new BigDecimal("175.00"), LocalDate.of(2026, 3, 12)));
        transactionRepository.save(new Transaction(carol, new BigDecimal("65.00"), LocalDate.of(2026, 3, 28)));
    }
}
