package com.yada.command;

import com.yada.model.DailyLog;
import com.yada.model.Food;

public class RemoveFoodCommand implements Command {
    private final DailyLog dailyLog;
    private int index; // we’ll determine this dynamically if we remove by Food
    private Food removedFood;
    private double removedServings;
    private boolean executed = false; // track whether execute() was called

    /**
     * Removes an entry at a specific index in the daily log.
     */
    public RemoveFoodCommand(DailyLog dailyLog, int index) {
        if (dailyLog == null) {
            throw new IllegalArgumentException("DailyLog cannot be null");
        }
        if (index < 0) {
            throw new IllegalArgumentException("Index must be non-negative");
        }
        if (index >= dailyLog.getEntries().size()) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        this.dailyLog = dailyLog;
        this.index = index;

    }

    /**
     * Removes the first entry matching the specified Food in the daily log.
     * Throws an IllegalArgumentException if no matching entry exists.
     */
    public RemoveFoodCommand(DailyLog dailyLog, Food food) {
        if (dailyLog == null) {
            throw new IllegalArgumentException("DailyLog cannot be null");
        }
        if (food == null) {
            throw new IllegalArgumentException("Food cannot be null");
        }

        this.dailyLog = dailyLog;

        // Find the first matching entry
        int foundIndex = -1;
        for (int i = 0; i < dailyLog.getEntries().size(); i++) {
            if (dailyLog.getEntries().get(i).getFood().equals(food)) {
                foundIndex = i;
                break;
            }
        }
        if (foundIndex == -1) {
            throw new IllegalArgumentException("Food not found in DailyLog: " + food.getIdentifier());
        }
        this.index = foundIndex;
    }

    @Override
    public void execute() {
        removedFood = dailyLog.getEntries().get(index).getFood();
        removedServings = dailyLog.getEntries().get(index).getServings();
        dailyLog.removeFood(index);
        executed = true;
    }

    @Override
    public void undo() {
        // Only restore if execute() was called
        if (executed && removedFood != null) {
            // Reinsert the removed entry at its original index
            dailyLog.insertEntryAt(index, new DailyLog.LogEntry(removedFood, removedServings));
        }
    }
}

