package com.yada.calculator;

import com.yada.model.DietGoalProfile;

public class MifflinStJeorCalculator implements CalorieCalculator {

    @Override
    public double calculateCalories(DietGoalProfile profile) {
        double base;
        if (profile.getGender() == DietGoalProfile.Gender.MALE) {
            // Equation for men
            base = 10.0 * profile.getWeight()
                 + 6.25 * profile.getHeight()
                 - 5.0 * profile.getAge()
                 + 5.0;
        } else {
            // Equation for women
            base = 10.0 * profile.getWeight()
                 + 6.25 * profile.getHeight()
                 - 5.0 * profile.getAge()
                 - 161.0;
        }

        // Multiply by activity factor
        return base * activityFactor(profile.getActivityLevel());
    }

    @Override
    public String getCalculatorName() {
        return "Mifflin-St Jeor";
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