package com.yada.calculator;

import com.yada.model.DietGoalProfile;

public interface CalorieCalculator {
    double calculateCalories(DietGoalProfile profile);
    String getCalculatorName();
}




