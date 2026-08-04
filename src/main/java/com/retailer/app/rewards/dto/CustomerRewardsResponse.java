package com.retailer.app.rewards.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CustomerRewardsResponse(
        @NotNull Long customerId,
        String customerName,
        List<MonthlyRewards> monthlyRewards,
        int totalPoints
) {}
