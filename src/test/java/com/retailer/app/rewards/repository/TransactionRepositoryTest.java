package com.retailer.app.rewards.repository;

import com.retailer.app.rewards.entity.Customer;
import com.retailer.app.rewards.entity.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CustomerRepository customerRepository;

    private Customer alice;
    private Customer bob;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        customerRepository.deleteAll();

        alice = customerRepository.save(new Customer("Alice"));
        bob = customerRepository.save(new Customer("Bob"));

        transactionRepository.save(new Transaction(alice, new BigDecimal("120.00"), LocalDate.of(2026, 3, 1)));
        transactionRepository.save(new Transaction(alice, new BigDecimal("75.00"), LocalDate.of(2026, 1, 15)));
        transactionRepository.save(new Transaction(alice, new BigDecimal("200.00"), LocalDate.of(2026, 2, 10)));
        transactionRepository.save(new Transaction(bob, new BigDecimal("300.00"), LocalDate.of(2026, 1, 5)));
    }

    @Test
    void findByCustomerIdOrderByDateAsc_returnsOnlyThatCustomersSorted() {
        List<Transaction> transactions = transactionRepository
                .findByCustomerIdOrderByDateAsc(alice.getId());

        assertThat(transactions).hasSize(3);
        assertThat(transactions.get(0).getDate()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(transactions.get(1).getDate()).isEqualTo(LocalDate.of(2026, 2, 10));
        assertThat(transactions.get(2).getDate()).isEqualTo(LocalDate.of(2026, 3, 1));
    }

    @Test
    void findByCustomerIdAndDateBetween_filtersDateRange() {
        List<Transaction> transactions = transactionRepository.findByCustomerIdAndDateBetween(
                alice.getId(),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31));

        assertThat(transactions).hasSize(1);
        assertThat(transactions.getFirst().getAmount()).isEqualByComparingTo("75.00");
    }

    @Test
    void findAllWithCustomer_loadsCustomerEagerly() {
        List<Transaction> all = transactionRepository.findAllWithCustomer();

        assertThat(all).hasSize(4);
        // Customer is loaded — no lazy loading exception
        all.forEach(t -> assertThat(t.getCustomer().getName()).isNotNull());
    }

    @Test
    void findByCustomerIdOrderByDateAsc_noTransactions_returnsEmptyList() {
        Customer noTxns = customerRepository.save(new Customer("Charlie"));

        List<Transaction> transactions = transactionRepository
                .findByCustomerIdOrderByDateAsc(noTxns.getId());

        assertThat(transactions).isEmpty();
    }
}
