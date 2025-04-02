package com.yada.calculator;

import com.yada.model.DietGoalProfile;

public class HarrisBenedictCalculator implements CalorieCalculator {

    @Override
    public double calculateCalories(DietGoalProfile profile) {
        double base;
        if (profile.getGender() == DietGoalProfile.Gender.MALE) {
            // Equation for men
            base = 88.362
                 + 13.397 * profile.getWeight()
                 + 4.799 * profile.getHeight()
                 - 5.677 * profile.getAge();
        } else {
            // Equation for women
            base = 447.593
                 + 9.247 * profile.getWeight()
                 + 3.098 * profile.getHeight()
                 - 4.330 * profile.getAge();
        }

        // Multiply by activity factor
        return base * activityFactor(profile.getActivityLevel());
    }

    @Override
    public String getCalculatorName() {
        return "Harris-Benedict";
    }

    private double activityFactor(DietGoalProfile.ActivityLevel level) {
        switch (level) {
            case DEFAULT:            return 1.0; // Default activity level
            case SEDENTARY:          return 1.2;
            case LIGHTLY_ACTIVE:     return 1.375;
            case MODERATELY_ACTIVE:  return 1.55;
            case VERY_ACTIVE:        return 1.725;
            case EXTRA_ACTIVE:       return 1.9;
            default:                 return 1.2;
        }
    }
}