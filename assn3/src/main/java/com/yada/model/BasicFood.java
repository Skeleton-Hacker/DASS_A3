package com.yada.model;

import java.util.List;

public class BasicFood extends Food {
    private double caloriesPerServing;

    public BasicFood(String identifier, List<String> keywords, double caloriesPerServing) {
        super(identifier, keywords);
        this.caloriesPerServing = caloriesPerServing;
    }

    @Override
    public double getCaloriesPerServing() {
        return caloriesPerServing;
    }

    // Builder pattern for easier creation
    public static class Builder {
        private String identifier;
        private List<String> keywords;
        private double caloriesPerServing;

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

        public BasicFood build() {
            return new BasicFood(identifier, keywords, caloriesPerServing);
        }
    }
}