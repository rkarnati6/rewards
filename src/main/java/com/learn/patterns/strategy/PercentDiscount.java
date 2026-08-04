package com.learn.patterns.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * EXERCISE 11.1 — Strategy implementation: percent off
 *
 * WHAT TO TYPE
 *   Constructor that accepts an int percent (0-100) and stores it.
 *
 *   Implement apply() to return:
 *      price.multiply(BigDecimal.valueOf(100 - percent))
 *           .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
 *
 *   E.g., percent=10 on price 100.00 → 90.00.
 */
public class PercentDiscount implements DiscountStrategy {

    public PercentDiscount(int percent) {
        // TODO: store the percent
    }

    @Override
    public BigDecimal apply(BigDecimal price) {
        // TODO
        return null;
    }
}
