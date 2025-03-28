package com.yada.model;

import java.util.List;
import java.util.ArrayList;

public class CompositeFood extends Food {
    private List<FoodComponent> components;

    public CompositeFood(String identifier, List<String> keywords) {
        super(identifier, keywords);
        this.components = new ArrayList<>();
    }

    public void addComponent(Food food, double servings) {
        components.add(new FoodComponent(food, servings));
    }

    @Override
    public double getCaloriesPerServing() {
        return components.stream()
            .mapToDouble(fc -> fc.food.getCaloriesPerServing() * fc.servings)
            .sum();
    }

    public List<FoodComponent> getComponents() {
        return new ArrayList<>(components);
    }

    // Static inner class to represent food components
    public static class FoodComponent {
        private Food food;
        private double servings;

        public FoodComponent(Food food, double servings) {
            this.food = food;
            this.servings = servings;
        }

        public Food getFood() {
            return food;
        }

        public double getServings() {
            return servings;
        }
    }

    // Builder pattern for easier creation
    public static class Builder {
        private String identifier;
        private List<String> keywords;
        private List<FoodComponent> components = new ArrayList<>();

        public Builder identifier(String identifier) {
            if (identifier == null || identifier.isEmpty()) {
                throw new IllegalArgumentException("Identifier cannot be null or empty");
            }
            this.identifier = identifier;
            return this;
        }

        public Builder keywords(List<String> keywords) {
            if (keywords == null) {
                throw new IllegalArgumentException("Keywords cannot be null");
            }
            this.keywords = keywords;
            return this;
        }

        public Builder addComponent(Food food, double servings) {
            if (food == null) {
                throw new IllegalArgumentException("Component food cannot be null");
            }

            if (servings < 0) {
                throw new IllegalArgumentException("Servings cannot be negative");
            }

            components.add(new FoodComponent(food, servings));
            return this;
        }

        public CompositeFood build() {
            if (identifier == null || identifier.isEmpty()) {
                throw new IllegalArgumentException("Identifier cannot be null or empty");
            }

            if (keywords == null) {
                throw new IllegalArgumentException("Keywords cannot be null");
            }

            CompositeFood compositeFood = new CompositeFood(identifier, keywords);
            components.forEach(fc -> compositeFood.addComponent(fc.getFood(), fc.getServings()));
            return compositeFood;
        }
    }
}