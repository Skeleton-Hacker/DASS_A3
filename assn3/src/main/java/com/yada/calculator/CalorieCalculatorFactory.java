package com.yada.calculator;

public class CalorieCalculatorFactory {
    public static CalorieCalculator getCalculator(CalculatorType type) {
        switch (type) {
            case BMR:
                return new BMRCalculator();
            case ACTIVITY_BASED:
                return new ActivityBasedCalculator();
            default:
                throw new IllegalArgumentException("Unknown calculator type: " + type);
        }
    }

    public enum CalculatorType {
        BMR,
        ACTIVITY_BASED
    }
}
