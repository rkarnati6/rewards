package com.retailer.app.rewards.service;

import com.retailer.app.rewards.dto.CreateCustomerRequest;
import com.retailer.app.rewards.dto.CustomerResponse;
import com.retailer.app.rewards.dto.CustomerRewardsResponse;
import com.retailer.app.rewards.dto.MonthlyRewards;
import com.retailer.app.rewards.entity.Customer;
import com.retailer.app.rewards.entity.Transaction;
import com.retailer.app.rewards.exception.CustomerNotFoundException;
import com.retailer.app.rewards.exception.DuplicateCustomerException;
import com.retailer.app.rewards.repository.CustomerRepository;
import com.retailer.app.rewards.repository.TransactionRepository;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RewardsService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final PointsCalculator pointsCalculator;


    public RewardsService(CustomerRepository customerRepository,
                          TransactionRepository transactionRepository,
                          PointsCalculator pointsCalculator) {
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.pointsCalculator = pointsCalculator;
    }

    public List<CustomerRewardsResponse> calculateRewardsForAllCustomers() {
        // JOIN FETCH avoids N+1 — loads customer with each transaction in a single query
        List<Transaction> allTransactions = transactionRepository.findAllWithCustomer();

        Map<Customer, List<Transaction>> transactionsByCustomer = allTransactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCustomer));

        // Include customers who have no transactions yet
        List<Customer> allCustomers = customerRepository.findAll();

        return allCustomers.stream()
                .map(customer -> toRewardsResponse(
                        customer,
                        transactionsByCustomer.getOrDefault(customer, List.of())))
                .toList();
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        String name = request.name().trim();
        if (customerRepository.existsByName(name)) {
            throw new DuplicateCustomerException(name);
        }
        Customer saved = customerRepository.save(new Customer(name));
        return new CustomerResponse(saved.getId(), saved.getName());
    }

    public CustomerRewardsResponse calculateRewardsForCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        List<Transaction> transactions = transactionRepository
                .findByCustomerIdOrderByDateAsc(customerId);

        return toRewardsResponse(customer, transactions);
    }

    private CustomerRewardsResponse toRewardsResponse(Customer customer,
                                                      List<Transaction> transactions) {

        List<MonthlyRewards> monthlyRewards = aggregatePointsByMonth(transactions);

        int totalPoints = monthlyRewards.stream()
                .mapToInt(MonthlyRewards::points)
                .sum();

        return new CustomerRewardsResponse(
                customer.getId(), customer.getName(), monthlyRewards, totalPoints);
    }

    private List<MonthlyRewards> aggregatePointsByMonth(List<Transaction> transactions) {
        Map<YearMonth, Integer> pointsByMonth = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getDate()),
                        Collectors.summingInt(t -> pointsCalculator.calculate(t.getAmount()))
                ));

        return pointsByMonth.entrySet().stream()
                .sorted(Comparator.comparing(Map.Entry::getKey))
                .map(entry -> new MonthlyRewards(entry.getKey(), entry.getValue()))
                .toList();
    }
}
