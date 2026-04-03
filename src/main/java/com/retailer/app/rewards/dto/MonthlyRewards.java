package com.retailer.app.rewards.dto;

import java.time.YearMonth;

public record MonthlyRewards(YearMonth month, int points) {
}
