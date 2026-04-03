package com.retailer.app.rewards.controller;

import com.retailer.app.rewards.dto.CustomerRewardsResponse;
import com.retailer.app.rewards.service.RewardsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rewards")
@Tag(name = "Rewards", description = "Customer reward points based on purchase transactions")
public class RewardsController {

    private final RewardsService rewardsService;

    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    @GetMapping
    @Operation(summary = "Get reward points for all customers",
               description = "Returns monthly breakdown and total points for every customer")
    public ResponseEntity<List<CustomerRewardsResponse>> getAllRewards() {
        return ResponseEntity.ok(rewardsService.calculateRewardsForAllCustomers());
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get reward points for a specific customer",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Rewards found"),
                   @ApiResponse(responseCode = "404", description = "Customer not found")
               })
    public ResponseEntity<CustomerRewardsResponse> getRewardsByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(rewardsService.calculateRewardsForCustomer(customerId));
    }
}
