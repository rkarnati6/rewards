package com.learn.patterns.strategy;

import java.math.BigDecimal;

/*
 * STRATEGY pattern — encapsulate a family of algorithms behind one
 * interface so they can be swapped at runtime.
 *
 * This is the contract. Implementations (NoDiscount, PercentDiscount,
 * FlatDiscount) plug in via the same shape.
 */
public interface DiscountStrategy {
    BigDecimal apply(BigDecimal price);
}
