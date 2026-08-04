package com.learn.patterns.strategy;

import java.math.BigDecimal;

/*
 * EXERCISE 11.1 — Strategy implementation: no discount
 *
 * WHAT TO TYPE
 *   Implement apply() to return the price unchanged.
 */
public class NoDiscount implements DiscountStrategy {
    @Override
    public BigDecimal apply(BigDecimal price) {
        // TODO
        return null;
    }
}
