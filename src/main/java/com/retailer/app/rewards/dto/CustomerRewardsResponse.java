package com.retailer.app.rewards.dto;

import java.util.List;

public record CustomerRewardsResponse(
        Long customerId,
        String customerName,
        List<MonthlyRewards> monthlyRewards,
        int totalPoints
) {}
