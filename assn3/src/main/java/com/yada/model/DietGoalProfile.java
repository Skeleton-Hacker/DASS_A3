package com.yada.model;

import java.util.Objects;

public class DietGoalProfile {
    
    public enum Gender { MALE, FEMALE }
    
    public enum ActivityLevel {
        DEFAULT(1),
        SEDENTARY(1.2),
        LIGHTLY_ACTIVE(1.375),
        MODERATELY_ACTIVE(1.55),
        VERY_ACTIVE(1.725),
        EXTRA_ACTIVE(1.9);
        
        private final double multiplier;
        ActivityLevel(double multiplier) { this.multiplier = multiplier; }
        public double getMultiplier() { return multiplier; }
    }
    
    private Gender gender;
    private double height; // in cm
    private double weight; // in kg
    private int age;
    private ActivityLevel activityLevel;
    
    private DietGoalProfile(Builder builder) {
        this.gender = builder.gender;
        this.height = builder.height;
        this.weight = builder.weight;
        this.age = builder.age;
        this.activityLevel = builder.activityLevel;
    }
    
    // Getter methods
    public Gender getGender() { return gender; }
    public double getHeight() { return height; }
    public double getWeight() { return weight; }
    public int getAge() { return age; }
    public ActivityLevel getActivityLevel() { return activityLevel; }
    
    // Setter methods with validations
    public void setGender(Gender gender) {
        if (gender == null) throw new IllegalArgumentException("Gender cannot be null");
        this.gender = gender;
    }
    
    public void setHeight(double height) {
        if (height <= 0) throw new IllegalArgumentException("Height must be positive");
        this.height = height;
    }
    
    public void setWeight(double weight) {
        if (weight <= 0) throw new IllegalArgumentException("Weight must be positive");
        this.weight = weight;
    }
    
    public void setAge(int age) {
        if (age <= 0) throw new IllegalArgumentException("Age must be positive");
        this.age = age;
    }
    
    public void setActivityLevel(ActivityLevel activityLevel) {
        if (activityLevel == null) {
            activityLevel = ActivityLevel.DEFAULT;
        }
        this.activityLevel = activityLevel;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DietGoalProfile)) return false;
        DietGoalProfile that = (DietGoalProfile) o;
        return Double.compare(that.height, height) == 0 &&
               Double.compare(that.weight, weight) == 0 &&
               age == that.age &&
               gender == that.gender &&
               activityLevel == that.activityLevel;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(gender, height, weight, age, activityLevel);
    }
    
    @Override
    public String toString() {
        return "DietGoalProfile{" +
                "gender=" + gender +
                ", height=" + height +
                ", weight=" + weight +
                ", age=" + age +
                ", activityLevel=" + activityLevel +
                '}';
    }
    
    public static class Builder {
        private Gender gender;
        private double height;
        private double weight;
        private int age;
        private ActivityLevel activityLevel;
        
        public Builder gender(Gender gender) {
            // if (gender == null) {
            //     throw new IllegalArgumentException("Gender cannot be null");
            // }
            this.gender = gender;
            return this;
        }
        
        public Builder height(double height) {
            // if (height <= 0) {
            //     throw new IllegalArgumentException("Height must be positive");
            // }
            this.height = height;
            return this;
        }
        
        public Builder weight(double weight) {
            // if (weight <= 0) {
            //     throw new IllegalArgumentException("Weight must be positive");
            // }
            this.weight = weight;
            return this;
        }
        
        public Builder age(int age) {
            // if (age <= 0) {
            //     throw new IllegalArgumentException("Age must be positive");
            // }
            this.age = age;
            return this;
        }
        
        public Builder activityLevel(ActivityLevel activityLevel) {
            // if (activityLevel == null) {
            //     activityLevel = ActivityLevel.DEFAULT;
            // }
            this.activityLevel = activityLevel;
            return this;
        }
        
        public DietGoalProfile build() {
            // Double-check critical values are set
            if (gender == null) {
                throw new IllegalArgumentException("Gender cannot be null");
            }
            if (height <= 0) {
                throw new IllegalArgumentException("Height must be positive");
            }
            if (weight <= 0) {
                throw new IllegalArgumentException("Weight must be positive");
            }
            if (age <= 0) {
                throw new IllegalArgumentException("Age must be positive");
            }
            if (activityLevel == null) {
                activityLevel = ActivityLevel.DEFAULT;
            }
            return new DietGoalProfile(this);
        }
    }
}