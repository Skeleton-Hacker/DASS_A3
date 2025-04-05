package com.yada.calculator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CalorieCalculatorFactoryTest {

    @Test
    public void testUnknownCalculatorType() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            CalorieCalculatorFactory.getCalculator(null); // or any unsupported enum
        });
        assertTrue(exception.getMessage().contains("Unknown calculator type"), "Should reject unknown calculator type");
    }
}