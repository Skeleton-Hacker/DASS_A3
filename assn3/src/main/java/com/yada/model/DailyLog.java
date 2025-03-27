package com.yada.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalDate date;
    private List<LogEntry> entries;

    public DailyLog(LocalDate date) {
        this.date = date;
        this.entries = new ArrayList<>();
    }

    public void addFood(Food food, double servings) {
        entries.add(new LogEntry(food, servings));
    }

    public void removeFood(Food food) {
        entries.removeIf(entry -> entry.food.equals(food));
    }

    public double getTotalCalories() {
        return entries.stream()
            .mapToDouble(entry -> entry.food.getCaloriesPerServing() * entry.servings)
            .sum();
    }

    public LocalDate getDate() {
        return date;
    }

    public List<LogEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    // Static inner class to represent log entries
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