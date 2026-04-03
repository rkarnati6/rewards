package com.retailer.app.rewards.service;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/**
 * Calculates reward points for a single transaction amount.
 *
 * Tier structure:
 *   $0   - $50:  0 points
 *   $50  - $100: 1 point per dollar over $50
 *   $100+:       2 points per dollar over $100 (plus 50 points from the first tier)
 */
@Component
public class PointsCalculator {

    private static final BigDecimal FIRST_TIER = new BigDecimal("50");
    private static final BigDecimal SECOND_TIER = new BigDecimal("100");

    public int calculate(BigDecimal amount) {
        if (amount == null || amount.compareTo(FIRST_TIER) <= 0) {
            return 0;
        }

        int points = 0;

        // Second tier: 2 points per dollar above $100
        if (amount.compareTo(SECOND_TIER) > 0) {
            BigDecimal aboveHundred = amount.subtract(SECOND_TIER);
            points += aboveHundred.intValue() * 2;
        }

        // First tier: 1 point per dollar between $50 and $100
        BigDecimal cappedAtHundred = amount.min(SECOND_TIER);
        points += cappedAtHundred.subtract(FIRST_TIER).intValue();

        return points;
    }
}
