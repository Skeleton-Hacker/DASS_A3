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
    private MifflinStJeorCalculator mifflinCalculator;
    private HarrisBenedictCalculator harrisCalculator;

    @BeforeEach
    public void setUp() {
        maleProfile = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)
            .weight(80.0)
            .age(30)
            .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
            .build();

        femaleProfile = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.FEMALE)
            .height(165.0)
            .weight(60.0)
            .age(25)
            .activityLevel(DietGoalProfile.ActivityLevel.LIGHTLY_ACTIVE)
            .build();

        mifflinCalculator = new MifflinStJeorCalculator();
        harrisCalculator = new HarrisBenedictCalculator();
    }

    @Test
    public void testMifflinStJeorCalculatorMale() {
        double calculated = mifflinCalculator.calculateCalories(maleProfile);
        // Expected value computed externally (allow some tolerance)
        double expected = 10 * maleProfile.getWeight() + 6.25 * maleProfile.getHeight() - 5 * maleProfile.getAge() + 5;
        expected = expected * maleProfile.getActivityLevel().getMultiplier();
        assertEquals(expected, calculated, 1.0, "Mifflin-St Jeor Male calculator should match expected formula");
    }

    @Test
    public void testHarrisBenedictCalculatorFemale() {
        double calculated = harrisCalculator.calculateCalories(femaleProfile);
        // Expected value computed externally for Harris-Benedict
        double expected = 447.593 + (9.247 * femaleProfile.getWeight())
                + (3.098 * femaleProfile.getHeight())
                - (4.330 * femaleProfile.getAge());
        expected = expected * femaleProfile.getActivityLevel().getMultiplier();
        assertEquals(expected, calculated, 1.0, "Harris-Benedict Female calculator should match expected formula");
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

        double mifflinCalc = mifflinCalculator.calculateCalories(profile);
        double harrisCalc = harrisCalculator.calculateCalories(profile);
        // Simply check that both calculators return a positive calorie count
        assertTrue(mifflinCalc > 0 && harrisCalc > 0, "Calorie calculations should be positive for any activity level");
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
                .build();
        });
        assertTrue(exception.getMessage().contains("Height must be positive"));
    }

    @Test
    public void testCalculationWithZeroWeight() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new DietGoalProfile.Builder()
                .gender(DietGoalProfile.Gender.MALE)
                .height(180.0)
                .weight(0.0)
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
                .age(0)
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
            DietGoalProfile invalidProfile = builder.build();
            mifflinCalculator.calculateCalories(invalidProfile);
        });

        assertTrue(exception.getMessage().contains("Gender cannot be null"));
    }
}