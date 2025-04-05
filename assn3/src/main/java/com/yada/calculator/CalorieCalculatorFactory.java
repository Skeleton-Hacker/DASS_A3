package com.yada.calculator;

public class CalorieCalculatorFactory {
    public static CalorieCalculator getCalculator(CalculatorType type) {
        if (type == null) {
            throw new IllegalArgumentException("Unknown calculator type: null");
        }
        switch (type) {
            case MIFFLIN_ST_JEOR:
                return new MifflinStJeorCalculator();
            case HARRIS_BENEDICT:
                return new HarrisBenedictCalculator();
            default:
                throw new IllegalArgumentException("Unknown calculator type: " + type);
        }
    }

    public enum CalculatorType {
        MIFFLIN_ST_JEOR,
        HARRIS_BENEDICT
    }
}
