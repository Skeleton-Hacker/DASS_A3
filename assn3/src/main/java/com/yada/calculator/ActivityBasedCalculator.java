package com.yada.calculator;

import com.yada.model.DietGoalProfile;

public class ActivityBasedCalculator implements CalorieCalculator {

    @Override
    public double calculateCalories(DietGoalProfile profile) {
        // E.g., do the same base BMR formula, then multiply by activity
        double bmr;
        if (profile.getGender() == DietGoalProfile.Gender.MALE) {
            bmr = 88.362
                    + (13.397 * profile.getWeight())
                    + (4.799 * profile.getHeight())
                    - (5.677 * profile.getAge());
        } else {
            bmr = 447.593
                    + (9.247 * profile.getWeight())
                    + (3.098 * profile.getHeight())
                    - (4.330 * profile.getAge());
        }
        return bmr * getActivityMultiplier(profile.getActivityLevel());
    }

    private double getActivityMultiplier(DietGoalProfile.ActivityLevel level) {
        switch (level) {
            case DEFAULT:
                return 1.0; // No activity multiplier
            case SEDENTARY:
                return 1.2;
            case LIGHTLY_ACTIVE:
                return 1.375;
            case MODERATELY_ACTIVE:
                return 1.55;
            case VERY_ACTIVE:
                return 1.725;
            case EXTRA_ACTIVE:
                return 1.9;
            default:
                throw new IllegalArgumentException("Unknown activity level: " + level);
        }
    }

    @Override
    public String getCalculatorName() {
        return "Activity-Based Calculator";
    }
}