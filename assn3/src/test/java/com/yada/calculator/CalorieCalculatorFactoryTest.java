package com.yada.calculator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CalorieCalculatorFactoryTest {

    @Test
    public void testGetBMRCalculator() {
        CalorieCalculator calculator =
                CalorieCalculatorFactory.getCalculator(CalorieCalculatorFactory.CalculatorType.BMR);
        assertTrue(calculator instanceof BMRCalculator, "Should return a BMRCalculator");
    }

    @Test
    public void testGetActivityBasedCalculator() {
        CalorieCalculator calculator =
                CalorieCalculatorFactory.getCalculator(CalorieCalculatorFactory.CalculatorType.ACTIVITY_BASED);
        assertTrue(calculator instanceof ActivityBasedCalculator, "Should return an ActivityBasedCalculator");
    }

    @Test
    public void testUnknownCalculatorType() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            CalorieCalculatorFactory.getCalculator(null); // or any unsupported enum
        });
        assertTrue(exception.getMessage().contains("Unknown calculator type"), "Should reject unknown calculator type");
    }
}