package com.yada.model;

import java.io.Serializable;
import java.time.LocalDate;

public class DietGoalProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Gender { MALE, FEMALE }
    public enum ActivityLevel { 
        SEDENTARY, LIGHT_ACTIVE, MODERATE_ACTIVE, VERY_ACTIVE, EXTRA_ACTIVE 
    }

    private Gender gender;
    private double height; // in cm
    private int age;
    private double weight; // in kg
    private ActivityLevel activityLevel;
    private LocalDate lastUpdated;

    public DietGoalProfile(Gender gender, double height, int age, 
                            double weight, ActivityLevel activityLevel) {
        this.gender = gender;
        this.height = height;
        this.age = age;
        this.weight = weight;
        this.activityLevel = activityLevel;
        this.lastUpdated = LocalDate.now();
    }

    // Getters and setters with validation
    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
        updateLastUpdated();
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        if (height > 0) {
            this.height = height;
            updateLastUpdated();
        } else {
            throw new IllegalArgumentException("Height must be positive");
        }
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age > 0) {
            this.age = age;
            updateLastUpdated();
        } else {
            throw new IllegalArgumentException("Age must be positive");
        }
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        if (weight > 0) {
            this.weight = weight;
            updateLastUpdated();
        } else {
            throw new IllegalArgumentException("Weight must be positive");
        }
    }

    public ActivityLevel getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(ActivityLevel activityLevel) {
        this.activityLevel = activityLevel;
        updateLastUpdated();
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    private void updateLastUpdated() {
        this.lastUpdated = LocalDate.now();
    }

    // Builder pattern for easier creation
    public static class Builder {
        private Gender gender;
        private double height;
        private int age;
        private double weight;
        private ActivityLevel activityLevel;

        public Builder gender(Gender gender) {
            this.gender = gender;
            return this;
        }

        public Builder height(double height) {
            this.height = height;
            return this;
        }

        public Builder age(int age) {
            this.age = age;
            return this;
        }

        public Builder weight(double weight) {
            this.weight = weight;
            return this;
        }

        public Builder activityLevel(ActivityLevel activityLevel) {
            this.activityLevel = activityLevel;
            return this;
        }

        public DietGoalProfile build() {
            return new DietGoalProfile(gender, height, age, weight, activityLevel);
        }
    }
}