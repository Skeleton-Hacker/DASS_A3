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
    private DietGoalProfile dailyProfile;

    public DailyLog(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date cannot be in the future");
        }
        this.date = date;
        this.entries = new ArrayList<>();
    }

    public DietGoalProfile getDailyProfile() {
        return dailyProfile;
    }

    public void setDailyProfile(DietGoalProfile profile) {
        this.dailyProfile = profile;
    }

    public void addFood(Food food, double servings) {
        // Merge repeated adds into one entry
        if (servings <= 0) {
            throw new IllegalArgumentException("Servings must be positive");
        }
        if(food == null) {
            throw new IllegalArgumentException("Food cannot be null");
        }
        for (LogEntry entry : entries) {
            if (entry.getFood().equals(food)) {
                entry.setServings(entry.getServings() + servings);
                return;
            }
        }
        // Otherwise create a new entry
        LogEntry newEntry = new LogEntry(food, servings);
        entries.add(newEntry);
    }

    public void removeFood(int index) {
        if (index < 0 || index >= entries.size()) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        entries.remove(index);
    }

    public void removeFood(Food food) {
        entries.removeIf(entry -> entry.getFood().equals(food));
    }

    public void updateServings(int index, double newServings) {
        if (newServings <= 0) {
            throw new IllegalArgumentException("Servings must be positive");
        }
        if (index < 0 || index >= entries.size()) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        LogEntry entry = entries.get(index);
        entry.setServings(newServings);
    }

    public void insertEntryAt(int index, LogEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("LogEntry cannot be null");
        }
        if (index < 0 || index > entries.size()) { // allow insertion at entries.size()
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        entries.add(index, entry);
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

        // Added setter to allow updating servings when re-adding the same Food
        public void setServings(double servings) {
            this.servings = servings;
        }
    }
}