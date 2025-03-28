package com.yada.calculator;

import com.yada.model.DietGoalProfile;

public class BMRCalculator implements CalorieCalculator {

    @Override
    public double calculateCalories(DietGoalProfile profile) {
        return calculateBasalMetabolicRate(profile);
    }

    private double calculateBasalMetabolicRate(DietGoalProfile profile) {
        if (profile.getGender() == DietGoalProfile.Gender.MALE) {
            return 88.362
                    + (13.397 * profile.getWeight())
                    + (4.799 * profile.getHeight())
                    - (5.677 * profile.getAge());
        } else {
            return 447.593
                    + (9.247 * profile.getWeight())
                    + (3.098 * profile.getHeight())
                    - (4.330 * profile.getAge());
        }
    }

    @Override
    public String getCalculatorName() {
        return "Basal Metabolic Rate (BMR) Calculator";
    }
}
