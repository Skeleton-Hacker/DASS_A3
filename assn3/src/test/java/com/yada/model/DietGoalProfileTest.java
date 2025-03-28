package com.yada.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

public class DietGoalProfileTest {
    
    private DietGoalProfile maleProfile;
    private DietGoalProfile femaleProfile;
    
    @BeforeEach
    public void setUp() {
        // Create a typical male profile
        maleProfile = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)  // cm
            .weight(80.0)   // kg
            .age(30)
            .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
            .build();
            
        // Create a typical female profile
        femaleProfile = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.FEMALE)
            .height(165.0)  // cm
            .weight(60.0)   // kg
            .age(25)
            .activityLevel(DietGoalProfile.ActivityLevel.LIGHTLY_ACTIVE)
            .build();
    }
    
    @Test
    public void testGetGender() {
        assertEquals(DietGoalProfile.Gender.MALE, maleProfile.getGender());
        assertEquals(DietGoalProfile.Gender.FEMALE, femaleProfile.getGender());
    }
    
    @Test
    public void testGetHeight() {
        assertEquals(180.0, maleProfile.getHeight(), 0.001);
        assertEquals(165.0, femaleProfile.getHeight(), 0.001);
    }
    
    @Test
    public void testGetWeight() {
        assertEquals(80.0, maleProfile.getWeight(), 0.001);
        assertEquals(60.0, femaleProfile.getWeight(), 0.001);
    }
    
    @Test
    public void testGetAge() {
        assertEquals(30, maleProfile.getAge());
        assertEquals(25, femaleProfile.getAge());
    }
    
    @Test
    public void testGetActivityLevel() {
        assertEquals(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE, maleProfile.getActivityLevel());
        assertEquals(DietGoalProfile.ActivityLevel.LIGHTLY_ACTIVE, femaleProfile.getActivityLevel());
    }
    
    @Test
    public void testSetMethods() {
        // Test setters
        maleProfile.setHeight(175.0);
        assertEquals(175.0, maleProfile.getHeight(), 0.001);
        
        maleProfile.setWeight(75.0);
        assertEquals(75.0, maleProfile.getWeight(), 0.001);
        
        maleProfile.setAge(35);
        assertEquals(35, maleProfile.getAge());
        
        maleProfile.setGender(DietGoalProfile.Gender.FEMALE);
        assertEquals(DietGoalProfile.Gender.FEMALE, maleProfile.getGender());
        
        maleProfile.setActivityLevel(DietGoalProfile.ActivityLevel.VERY_ACTIVE);
        assertEquals(DietGoalProfile.ActivityLevel.VERY_ACTIVE, maleProfile.getActivityLevel());
    }
    
    @Test
    public void testBuilderNegativeHeight() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new DietGoalProfile.Builder()
                .gender(DietGoalProfile.Gender.MALE)
                .height(-1.0)
                .weight(80.0)
                .age(30)
                .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Height must be positive"));
    }
    
    @Test
    public void testBuilderZeroHeight() {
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
    public void testBuilderNegativeWeight() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new DietGoalProfile.Builder()
                .gender(DietGoalProfile.Gender.MALE)
                .height(180.0)
                .weight(-1.0)
                .age(30)
                .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Weight must be positive"));
    }
    
    @Test
    public void testBuilderZeroWeight() {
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
    public void testBuilderNegativeAge() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new DietGoalProfile.Builder()
                .gender(DietGoalProfile.Gender.MALE)
                .height(180.0)
                .weight(80.0)
                .age(-1)
                .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Age must be positive"));
    }
    
    @Test
    public void testBuilderZeroAge() {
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
    public void testBuilderNullGender() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new DietGoalProfile.Builder()
                .gender(null)
                .height(180.0)
                .weight(80.0)
                .age(30)
                .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Gender cannot be null"));
    }
       
    @ParameterizedTest
    @EnumSource(DietGoalProfile.ActivityLevel.class)
    public void testActivityLevelMultiplier(DietGoalProfile.ActivityLevel level) {
        // Activity level multipliers should be between 1.0 and 2.0
        double multiplier = level.getMultiplier();
        assertTrue(multiplier >= 1.0 && multiplier <= 2.0, 
            "Activity level multiplier should be between 1.0 and 2.0");
    }
    
    @Test
    public void testEquals() {
        DietGoalProfile profile1 = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)
            .weight(80.0)
            .age(30)
            .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
            .build();
            
        DietGoalProfile profile2 = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)
            .weight(80.0)
            .age(30)
            .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
            .build();
            
        DietGoalProfile differentProfile = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.FEMALE)
            .height(165.0)
            .weight(60.0)
            .age(25)
            .activityLevel(DietGoalProfile.ActivityLevel.LIGHTLY_ACTIVE)
            .build();
            
        assertEquals(profile1, profile1, "Profile should equal itself");
        assertEquals(profile1, profile2, "Profiles with same data should be equal");
        assertNotEquals(profile1, differentProfile, "Profiles with different data should not be equal");
        assertNotEquals(profile1, null, "Profile should not equal null");
        assertNotEquals(profile1, "string", "Profile should not equal different type");
    }
    
    @Test
    public void testHashCode() {
        DietGoalProfile profile1 = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)
            .weight(80.0)
            .age(30)
            .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
            .build();
            
        DietGoalProfile profile2 = new DietGoalProfile.Builder()
            .gender(DietGoalProfile.Gender.MALE)
            .height(180.0)
            .weight(80.0)
            .age(30)
            .activityLevel(DietGoalProfile.ActivityLevel.MODERATELY_ACTIVE)
            .build();
            
        assertEquals(profile1.hashCode(), profile2.hashCode(), "Equal profiles should have same hash code");
    }
    
    @Test
    public void testToString() {
        String profileString = maleProfile.toString();
        
        // Check that the string contains all the important information
        assertTrue(profileString.contains("MALE"), "String should contain gender");
        assertTrue(profileString.contains("180.0"), "String should contain height");
        assertTrue(profileString.contains("80.0"), "String should contain weight");
        assertTrue(profileString.contains("30"), "String should contain age");
        assertTrue(profileString.contains("MODERATELY_ACTIVE"), "String should contain activity level");
    }
}