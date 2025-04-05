package com.yada.model;

import java.util.List;
import java.util.Objects;

public class BasicFood extends Food {
    private double caloriesPerServing;
    // Add new fields for extended nutrition info if needed
    // private double protein;
    // private double carbohydrates;
    // private double fiber;
    // private double fat;
    // private double saturatedFat;
    // more can be added if needed

    public BasicFood(String identifier, List<String> keywords, double caloriesPerServing) {
        super(identifier, keywords);
        this.caloriesPerServing = caloriesPerServing;
    }

    // public BasicFood(String identifier, List<String> keywords, double caloriesPerServing, 
    //                 double protein, double carbohydrates, double fiber, 
    //                 double fat, double saturatedFat) {
    //     super(identifier, keywords);
    //     this.caloriesPerServing = caloriesPerServing;
    //     this.protein = protein;
    //     this.carbohydrates = carbohydrates;
    //     this.fiber = fiber;
    //     this.fat = fat;
    //     this.saturatedFat = saturatedFat;
    //     add other nutritional info initialization if needed
    // }

    @Override
    public double getCaloriesPerServing() {
        return caloriesPerServing;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BasicFood other = (BasicFood) o;
        return Objects.equals(getIdentifier(), other.getIdentifier());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdentifier());
    }

    // Getters for all the new nutritional information
    // public double getProtein() {
    //     return protein;
    // }

    // public double getCarbohydrates() {
    //     return carbohydrates;
    // }

    // public double getFiber() {
    //     return fiber;
    // }

    // public double getFat() {
    //     return fat;
    // }

    // public double getSaturatedFat() {
    //     return saturatedFat;
    // }
    // Add other getters if needed

    // Builder pattern for easier creation
    public static class Builder {
        private String identifier;
        private List<String> keywords;
        private double caloriesPerServing;
 // Existing methods
       // private double protein = 0;
        // private double carbohydrates = 0;
        // private double fiber = 0;
        // private double fat = 0;
        // private double saturatedFat = 0;

        // Existing methods
        public Builder identifier(String identifier) {
            this.identifier = identifier;
            return this;
        }

        public Builder keywords(List<String> keywords) {
            this.keywords = keywords;
            return this;
        }

        public Builder caloriesPerServing(double calories) {
            this.caloriesPerServing = calories;
            return this;
        }

        // // New builder methods
        // public Builder protein(double protein) {
        //     this.protein = protein;
        //     return this;
        // }

        // public Builder carbohydrates(double carbs) {
        //     this.carbohydrates = carbs;
        //     return this;
        // }

        // public Builder fiber(double fiber) {
        //     this.fiber = fiber;
        //     return this;
        // }

        // public Builder fat(double fat) {
        //     this.fat = fat;
        //     return this;
        // }

        // public Builder saturatedFat(double saturatedFat) {
        //     this.saturatedFat = saturatedFat;
        //     return this;
        // }
        
        public BasicFood build() {
            if (identifier == null || identifier.trim().isEmpty()) {
                throw new IllegalArgumentException("Identifier cannot be null or empty");
            }
            if (keywords == null) {
                throw new IllegalArgumentException("Keywords cannot be null");
            }
            if (caloriesPerServing < 0) {
                throw new IllegalArgumentException("Calories cannot be negative");
            }
            return new BasicFood(identifier, keywords, caloriesPerServing);
        }

        // public BasicFood build() {
        //     return new BasicFood(identifier, keywords, caloriesPerServing, 
        //                       protein, carbohydrates, fiber, fat, saturatedFat);
        // }
    }
}