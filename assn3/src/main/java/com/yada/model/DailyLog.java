package com.yada.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DailyLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDate date;
    private final List<LogEntry> entries;

    public DailyLog(LocalDate date) {
        this.date = date;
        this.entries = new ArrayList<>();
    }

    public void addFood(Food food, double servings) {
        if (food == null) {
            throw new IllegalArgumentException("Food cannot be null");
        }
        if (servings <= 0) {
            throw new IllegalArgumentException("Servings must be positive");
        }
        entries.add(new LogEntry(food, servings));
    }

    // Overloaded removeFood to remove by index
    public void removeFood(int index) {
        if (index < 0 || index >= entries.size()) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        entries.remove(index);
    }

    // Existing removeFood(Food food)
    public void removeFood(Food food) {
        entries.removeIf(entry -> entry.getFood().equals(food));
    }

    // New updateServings method
    public void updateServings(int index, double newServings) {
        if (newServings <= 0) {
            throw new IllegalArgumentException("Servings must be positive");
        }
        if (index < 0 || index >= entries.size()) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        LogEntry entry = entries.get(index);
        entries.set(index, new LogEntry(entry.getFood(), newServings));
    }

    public double getTotalCalories() {
        return entries.stream()
            .mapToDouble(entry -> entry.getFood().getCaloriesPerServing() * entry.getServings())
            .sum();
    }

    public LocalDate getDate() {
        return date;
    }

    public List<LogEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        DailyLog other = (DailyLog) obj;
        return Objects.equals(date, other.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }

    public static class LogEntry implements Serializable {
        private Food food;
        private double servings;

        public LogEntry(Food food, double servings) {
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
}