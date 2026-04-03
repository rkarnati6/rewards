package com.retailer.app.rewards.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.retailer.app.rewards.entity.Customer;
import com.retailer.app.rewards.entity.Transaction;
import com.retailer.app.rewards.repository.CustomerRepository;
import com.retailer.app.rewards.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RewardsControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private Customer customer;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        customerRepository.deleteAll();

        customer = customerRepository.save(new Customer("Jane Doe"));
        transactionRepository.save(new Transaction(customer, new BigDecimal("120.00"), LocalDate.of(2026, 1, 15)));
        transactionRepository.save(new Transaction(customer, new BigDecimal("75.00"), LocalDate.of(2026, 2, 10)));
        transactionRepository.save(new Transaction(customer, new BigDecimal("200.00"), LocalDate.of(2026, 3, 5)));
    }

    @Test
    void getAllRewards_returnsAllCustomers() throws Exception {
        mockMvc.perform(get("/api/rewards").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].customerName", is("Jane Doe")))
                .andExpect(jsonPath("$[0].totalPoints", is(365)));
    }

    @Test
    void getRewards_returnsMonthlyBreakdown() throws Exception {
        mockMvc.perform(get("/api/rewards/{id}", customer.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName", is("Jane Doe")))
                .andExpect(jsonPath("$.monthlyRewards", hasSize(3)))
                .andExpect(jsonPath("$.monthlyRewards[0].month", is("2026-01")))
                .andExpect(jsonPath("$.monthlyRewards[0].points", is(90)))
                .andExpect(jsonPath("$.monthlyRewards[1].month", is("2026-02")))
                .andExpect(jsonPath("$.monthlyRewards[1].points", is(25)))
                .andExpect(jsonPath("$.monthlyRewards[2].month", is("2026-03")))
                .andExpect(jsonPath("$.monthlyRewards[2].points", is(250)))
                .andExpect(jsonPath("$.totalPoints", is(365)));
    }

    @Test
    void getRewards_unknownCustomer_returns404() throws Exception {
        mockMvc.perform(get("/api/rewards/9999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void getRewards_multipleTransactionsSameMonth_aggregatesPoints() throws Exception {
        transactionRepository.save(new Transaction(customer, new BigDecimal("150.00"), LocalDate.of(2026, 1, 20)));

        mockMvc.perform(get("/api/rewards/{id}", customer.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyRewards[0].month", is("2026-01")))
                .andExpect(jsonPath("$.monthlyRewards[0].points", is(240)));
        // 90 ($120) + 150 ($150) = 240
    }
}
