package com.yada.calculator;

import com.yada.model.DietGoalProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

public class CalorieCalculatorTest {

    private DietGoalProfile maleProfile;
    private DietGoalProfile femaleProfile;
    private ActivityBasedCalculator activityCalculator;
    private BMRCalculator bmrCalculator;

    @BeforeEach
    public void setUp() {
        // For BMR tests: omit activityLevel so we get a pure BMR calculation
        maleProfile = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)
            .weight(80.0)
            .age(30)
            .build();

        femaleProfile = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.FEMALE)
            .height(165.0)
            .weight(60.0)
            .age(25)
            .build();

        // Create the calculators
        activityCalculator = new ActivityBasedCalculator();
        bmrCalculator = new BMRCalculator();
    }

    @Test
    public void testBMRCalculatorMale() {
        double expectedBMR = 88.362 + (13.397 * 80.0) + (4.799 * 180.0) - (5.677 * 30);
        double calculatedBMR = bmrCalculator.calculateCalories(maleProfile);
        assertEquals(expectedBMR, calculatedBMR, 1.0, "Male BMR should match Harris-Benedict formula without activity.");
    }

    @Test
    public void testBMRCalculatorFemale() {
        double expectedBMR = 447.593 + (9.247 * 60.0) + (3.098 * 165.0) - (4.330 * 25);
        double calculatedBMR = bmrCalculator.calculateCalories(femaleProfile);
        assertEquals(expectedBMR, calculatedBMR, 1.0, "Female BMR should match Harris-Benedict formula without activity.");
    }

    @Test
    public void testActivityBasedCalculatorMale() {
        // Here we define a version of the male profile WITH an activity level
        DietGoalProfile maleProfileWithActivity = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)
            .weight(80.0)
            .age(30)
            .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
            .build();

        double baseBMR = bmrCalculator.calculateCalories(maleProfileWithActivity);
        double multiplier = DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE.getMultiplier();
        double expectedCalories = baseBMR * multiplier;

        double calculatedCalories = activityCalculator.calculateCalories(maleProfileWithActivity);
        assertEquals(expectedCalories, calculatedCalories, 1.0, 
            "Activity-based calculation should multiply the BMR by the user’s activity level.");
    }

    @Test
    public void testActivityBasedCalculatorFemale() {
        // Same approach for the female profile
        DietGoalProfile femaleProfileWithActivity = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.FEMALE)
            .height(165.0)
            .weight(60.0)
            .age(25)
            .activityLevel(DietGoalProfile.ActivityLevel.LIGHTLY_ACTIVE)
            .build();

        double baseBMR = bmrCalculator.calculateCalories(femaleProfileWithActivity);
        double multiplier = DietGoalProfile.ActivityLevel.LIGHTLY_ACTIVE.getMultiplier();
        double expectedCalories = baseBMR * multiplier;

        double calculatedCalories = activityCalculator.calculateCalories(femaleProfileWithActivity);
        assertEquals(expectedCalories, calculatedCalories, 1.0, 
            "Should multiply BMR by lightly active multiplier.");
    }

    @Test
    public void testCalculationWithZeroHeight() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new DietGoalProfile.Builder()
                .gender(DietGoalProfile.Gender.MALE)
                .height(0.0)
                .weight(80.0)
                .age(30)
                .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
                .build(); // This is where the exception is thrown
        });
        assertTrue(exception.getMessage().contains("Height must be positive"));
    }

    @Test
    public void testCalculationWithZeroWeight() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new DietGoalProfile.Builder()
                .gender(DietGoalProfile.Gender.MALE)
                .height(180.0)
                .weight(0.0)  // invalid weight
                .age(30)
                .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
                .build();
        });
        assertTrue(exception.getMessage().contains("Weight must be positive"));
    }

    @Test
    public void testCalculationWithZeroAge() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> { 
            new DietGoalProfile.Builder()
                .gender(DietGoalProfile.Gender.MALE)
                .height(180.0)
                .weight(80.0)
                .age(0)  // invalid age
                .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
                .build();
        });

        assertTrue(exception.getMessage().contains("Age must be positive"));
    }

    @Test
    public void testCalculationWithNullGender() {
        DietGoalProfile.Builder builder = new DietGoalProfile.Builder()
            .height(180.0)
            .weight(80.0)
            .age(30)
            .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            // We don't set a gender, which should cause build() to throw an exception
            DietGoalProfile invalidProfile = builder.build();
            bmrCalculator.calculateCalories(invalidProfile);
        });

        assertTrue(exception.getMessage().contains("Gender cannot be null"));
    }

    @ParameterizedTest
    @EnumSource(DietGoalProfile.ActivityLevel.class)
    public void testAllActivityLevels(DietGoalProfile.ActivityLevel level) {
        DietGoalProfile profile = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)
            .weight(80.0)
            .age(30)
            .activityLevel(level)
            .build();

        double bmr = bmrCalculator.calculateCalories(profile);
        double expectedCalories = bmr * level.getMultiplier();
        double calculatedCalories = activityCalculator.calculateCalories(profile);

        assertEquals(expectedCalories, calculatedCalories, 1.0,
            "Activity-based calculation should work for all activity levels");
    }
}