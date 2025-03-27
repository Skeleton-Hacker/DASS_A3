package com.yada.calculator;

import com.yada.model.DietGoalProfile;

public class ActivityBasedCalculator implements CalorieCalculator {
    @Override
    public double calculateCalories(DietGoalProfile profile) {
        double baseCalories = calculateBaseCalories(profile);
        return applyActivityMultiplier(baseCalories, profile.getActivityLevel());
    }

    private double calculateBaseCalories(DietGoalProfile profile) {
        // More simplified approach based on weight and general activity
        return profile.getWeight() * 
               (profile.getGender() == DietGoalProfile.Gender.MALE ? 24 : 22);
    }

    private double applyActivityMultiplier(double baseCalories, DietGoalProfile.ActivityLevel level) {
        return baseCalories * getActivityMultiplier(level);
    }

    private double getActivityMultiplier(DietGoalProfile.ActivityLevel level) {
        return switch (level) {
            case SEDENTARY -> 1.1;
            case LIGHT_ACTIVE -> 1.3;
            case MODERATE_ACTIVE -> 1.5;
            case VERY_ACTIVE -> 1.7;
            case EXTRA_ACTIVE -> 1.9;
        };
    }

    @Override
    public String getCalculatorName() {
        return "Activity-Based Calorie Calculator";
    }
}