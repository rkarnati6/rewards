package com.retailer.app.rewards.service;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointsCalculatorTest {

    private PointsCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PointsCalculator();
    }

    @Test
    void zeroAmount_returnsZeroPoints() {
        assertThat(calculator.calculate(BigDecimal.ZERO)).isZero();
    }

    @Test
    void belowFifty_returnsZeroPoints() {
        assertThat(calculator.calculate(new BigDecimal("49.99"))).isZero();
    }

    @Test
    void exactlyFifty_returnsZeroPoints() {
        assertThat(calculator.calculate(new BigDecimal("50.00"))).isZero();
    }

    @Test
    void betweenFiftyAndHundred_returnsFirstTierOnly() {
        // $75 = 25 points (1pt per dollar between $50-$100)
        assertThat(calculator.calculate(new BigDecimal("75.00"))).isEqualTo(25);
    }

    @Test
    void exactlyHundred_returnsFiftyFirstTierPoints() {
        // $100 = 50 points (1pt x $50)
        assertThat(calculator.calculate(new BigDecimal("100.00"))).isEqualTo(50);
    }

    @Test
    void overHundred_returnsBothTiers() {
        // $120 = (2pt x $20) + (1pt x $50) = 40 + 50 = 90
        assertThat(calculator.calculate(new BigDecimal("120.00"))).isEqualTo(90);
    }

    @Test
    void twoHundred_returns250Points() {
        // $200 = (2pt x $100) + (1pt x $50) = 200 + 50 = 250
        assertThat(calculator.calculate(new BigDecimal("200.00"))).isEqualTo(250);
    }

    @Test
    void largeAmount_calculatesCorrectly() {
        // $500 = (2pt x $400) + (1pt x $50) = 800 + 50 = 850
        assertThat(calculator.calculate(new BigDecimal("500.00"))).isEqualTo(850);
    }

    @Test
    void nullAmount_returnsZero() {
        assertThat(calculator.calculate(null)).isZero();
    }

    @Test
    void negativeAmount_returnsZero() {
        assertThat(calculator.calculate(new BigDecimal("-10.00"))).isZero();
    }

    @Test
    void fractionalDollars_truncatedNotRounded() {
        // $120.99 → intValue of $20.99 = 20 → (2 x 20) + 50 = 90
        assertThat(calculator.calculate(new BigDecimal("120.99"))).isEqualTo(90);
    }
}
