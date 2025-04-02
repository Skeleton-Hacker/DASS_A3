package com.yada.calculator;

public class CalorieCalculatorFactory {
    public static CalorieCalculator getCalculator(CalculatorType type) {
        if (type == null) {
            throw new IllegalArgumentException("Unknown calculator type: null");
        }
        switch (type) {
            case BMR:
                return new BMRCalculator();
            case ACTIVITY_BASED:
                return new ActivityBasedCalculator();
            case MIFFLIN_ST_JEOR:
                return new MifflinStJeorCalculator();
            case HARRIS_BENEDICT:
                return new HarrisBenedictCalculator();
            default:
                throw new IllegalArgumentException("Unknown calculator type: " + type);
        }
    }

    public static CalorieCalculator createCalculator(int choice) {
        switch (choice) {
            case 1:
                return new MifflinStJeorCalculator();
            case 2:
                return new HarrisBenedictCalculator();
            default:
                throw new IllegalArgumentException("Unknown calculator choice: " + choice);
        }
    }

    public enum CalculatorType {
        BMR,
        ACTIVITY_BASED,
        MIFFLIN_ST_JEOR,
        HARRIS_BENEDICT
    }
}
