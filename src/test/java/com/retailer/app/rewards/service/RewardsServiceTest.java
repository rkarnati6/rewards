package com.retailer.app.rewards.service;

import com.retailer.app.rewards.dto.CustomerRewardsResponse;
import com.retailer.app.rewards.dto.MonthlyRewards;
import com.retailer.app.rewards.entity.Customer;
import com.retailer.app.rewards.entity.Transaction;
import com.retailer.app.rewards.exception.CustomerNotFoundException;
import com.retailer.app.rewards.repository.CustomerRepository;
import com.retailer.app.rewards.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RewardsServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Spy
    private PointsCalculator pointsCalculator;

    @InjectMocks
    private RewardsService rewardsService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer("Test User");
        testCustomer.setId(1L);
    }

    @Test
    void calculateRewardsForCustomer_groupsByMonthAndSumsPoints() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(transactionRepository.findByCustomerIdOrderByDateAsc(1L)).thenReturn(List.of(
                new Transaction(testCustomer, new BigDecimal("120.00"), LocalDate.of(2026, 1, 15)),
                new Transaction(testCustomer, new BigDecimal("75.00"), LocalDate.of(2026, 1, 28)),
                new Transaction(testCustomer, new BigDecimal("200.00"), LocalDate.of(2026, 2, 10))
        ));

        CustomerRewardsResponse rewards = rewardsService.calculateRewardsForCustomer(1L);

        assertThat(rewards.customerName()).isEqualTo("Test User");
        assertThat(rewards.monthlyRewards()).hasSize(2);

        MonthlyRewards jan = rewards.monthlyRewards().getFirst();
        assertThat(jan.month()).isEqualTo(YearMonth.of(2026, 1));
        assertThat(jan.points()).isEqualTo(115); // 90 + 25

        MonthlyRewards feb = rewards.monthlyRewards().get(1);
        assertThat(feb.month()).isEqualTo(YearMonth.of(2026, 2));
        assertThat(feb.points()).isEqualTo(250);

        assertThat(rewards.totalPoints()).isEqualTo(365);
    }

    @Test
    void calculateRewardsForCustomer_noTransactions_returnsZeroPoints() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(transactionRepository.findByCustomerIdOrderByDateAsc(1L)).thenReturn(List.of());

        CustomerRewardsResponse rewards = rewardsService.calculateRewardsForCustomer(1L);

        assertThat(rewards.monthlyRewards()).isEmpty();
        assertThat(rewards.totalPoints()).isZero();
    }

    @Test
    void calculateRewardsForCustomer_unknownId_throwsNotFoundException() {
        when(customerRepository.findById(9999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rewardsService.calculateRewardsForCustomer(9999L))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("9999");
    }

    @Test
    void calculateRewardsForAllCustomers_includesCustomersWithNoTransactions() {
        Customer alice = new Customer("Alice");
        alice.setId(1L);
        Customer bob = new Customer("Bob");
        bob.setId(2L);

        when(customerRepository.findAll()).thenReturn(List.of(alice, bob));
        when(transactionRepository.findAllWithCustomer()).thenReturn(List.of(
                new Transaction(alice, new BigDecimal("120.00"), LocalDate.of(2026, 1, 15))
        ));

        List<CustomerRewardsResponse> all = rewardsService.calculateRewardsForAllCustomers();

        assertThat(all).hasSize(2);
        assertThat(all.get(0).totalPoints()).isEqualTo(90);  // Alice has transactions
        assertThat(all.get(1).totalPoints()).isZero();        // Bob has none
    }

    @Test
    void calculateRewardsForCustomer_multipleTransactionsSameMonth_aggregates() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(transactionRepository.findByCustomerIdOrderByDateAsc(1L)).thenReturn(List.of(
                new Transaction(testCustomer, new BigDecimal("120.00"), LocalDate.of(2026, 3, 1)),
                new Transaction(testCustomer, new BigDecimal("150.00"), LocalDate.of(2026, 3, 15)),
                new Transaction(testCustomer, new BigDecimal("80.00"), LocalDate.of(2026, 3, 28))
        ));

        CustomerRewardsResponse rewards = rewardsService.calculateRewardsForCustomer(1L);

        assertThat(rewards.monthlyRewards()).hasSize(1);
        // $120=90, $150=150, $80=30 → total=270
        assertThat(rewards.monthlyRewards().getFirst().points()).isEqualTo(270);
    }

    @Test
    void calculateRewardsForCustomer_monthsReturnedInChronologicalOrder() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(transactionRepository.findByCustomerIdOrderByDateAsc(1L)).thenReturn(List.of(
                new Transaction(testCustomer, new BigDecimal("120.00"), LocalDate.of(2026, 3, 1)),
                new Transaction(testCustomer, new BigDecimal("120.00"), LocalDate.of(2026, 1, 1)),
                new Transaction(testCustomer, new BigDecimal("120.00"), LocalDate.of(2026, 2, 1))
        ));

        CustomerRewardsResponse rewards = rewardsService.calculateRewardsForCustomer(1L);

        assertThat(rewards.monthlyRewards()).extracting(MonthlyRewards::month)
                .containsExactly(
                        YearMonth.of(2026, 1),
                        YearMonth.of(2026, 2),
                        YearMonth.of(2026, 3));
    }

    @Test
    void calculateRewardsForCustomer_transactionsBelowThreshold_returnZeroPoints() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(transactionRepository.findByCustomerIdOrderByDateAsc(1L)).thenReturn(List.of(
                new Transaction(testCustomer, new BigDecimal("30.00"), LocalDate.of(2026, 1, 5)),
                new Transaction(testCustomer, new BigDecimal("49.99"), LocalDate.of(2026, 1, 20))
        ));

        CustomerRewardsResponse rewards = rewardsService.calculateRewardsForCustomer(1L);

        assertThat(rewards.monthlyRewards()).hasSize(1);
        assertThat(rewards.monthlyRewards().getFirst().points()).isZero();
        assertThat(rewards.totalPoints()).isZero();
    }
}
