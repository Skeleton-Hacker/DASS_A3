package com.yada.calculator;

import com.yada.model.DietGoalProfile;

public class BMRCalculator implements CalorieCalculator {
    @Override
    public double calculateCalories(DietGoalProfile profile) {
        double bmr = calculateBasalMetabolicRate(profile);
        return applyActivityMultiplier(bmr, profile.getActivityLevel());
    }

    private double calculateBasalMetabolicRate(DietGoalProfile profile) {
        if (profile.getGender() == DietGoalProfile.Gender.MALE) {
            return 88.362 +
                   (13.397 * profile.getWeight()) +
                   (4.799 * profile.getHeight()) -
                   (5.677 * profile.getAge());
        } else {
            return 447.593 +
                   (9.247 * profile.getWeight()) +
                   (3.098 * profile.getHeight()) -
                   (4.330 * profile.getAge());
        }
    }

    private double applyActivityMultiplier(double bmr, DietGoalProfile.ActivityLevel level) {
        return bmr * getActivityMultiplier(level);
    }

    private double getActivityMultiplier(DietGoalProfile.ActivityLevel level) {
        switch (level) {
            case SEDENTARY:
                return 1.2;
            case LIGHT_ACTIVE:
                return 1.375;
            case MODERATE_ACTIVE:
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
        return "Basal Metabolic Rate (BMR) Calculator";
    }
}
