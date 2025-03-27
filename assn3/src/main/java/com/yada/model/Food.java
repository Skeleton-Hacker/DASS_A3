package com.yada.model;

import java.util.List;
import java.util.ArrayList;
import java.io.Serializable;

public abstract class Food implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String identifier;
    private List<String> keywords;

    public Food(String identifier, List<String> keywords) {
        this.identifier = identifier;
        this.keywords = new ArrayList<>(keywords);
    }

    public abstract double getCaloriesPerServing();
    
    public String getIdentifier() {
        return identifier;
    }

    public List<String> getKeywords() {
        return new ArrayList<>(keywords);
    }

    public void addKeyword(String keyword) {
        if (!keywords.contains(keyword)) {
            keywords.add(keyword);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Food)) return false;
        Food food = (Food) o;
        return identifier.equals(food.identifier);
    }

    @Override
    public int hashCode() {
        return identifier.hashCode();
    }
}