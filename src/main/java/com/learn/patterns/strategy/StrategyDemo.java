package com.learn.patterns.strategy;

import java.math.BigDecimal;

/*
 * Demo — picks a strategy at "runtime" based on a config string.
 * In Spring this is `@Qualifier` + multiple `@Component`s implementing
 * the same interface, chosen at injection or via Map<String, DiscountStrategy>.
 */
public class StrategyDemo {
    public static void main(String[] args) {
        BigDecimal price = new BigDecimal("100.00");

        DiscountStrategy none    = new NoDiscount();
        DiscountStrategy ten     = new PercentDiscount(10);
        DiscountStrategy fifteen = new PercentDiscount(15);

        System.out.println("Original:        " + price);
        System.out.println("No discount:     " + none.apply(price));
        System.out.println("10% off:         " + ten.apply(price));
        System.out.println("15% off:         " + fifteen.apply(price));
    }
}
