package com.yada.command;

import com.yada.model.DailyLog;
import com.yada.model.Food;
// import com.yada.model.DailyLog.LogEntry;

public class RemoveFoodCommand implements Command {
    private final DailyLog dailyLog;
    private final int index;
    private Food removedFood;
    private double removedServings;
    private boolean executed = false; // Track whether execute() has been called

    public RemoveFoodCommand(DailyLog dailyLog, int index) {
        if (dailyLog == null) {
            throw new IllegalArgumentException("DailyLog cannot be null");
        }
        
        if (index < 0) {
            throw new IllegalArgumentException("Index must be non-negative");
        }
        
        // Change this to check bounds and throw IndexOutOfBoundsException
        if (index >= dailyLog.getEntries().size()) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        
        this.dailyLog = dailyLog;
        this.index = index;
    }

    @Override
    public void execute() {
        // Save the food we're removing so we can restore it on undo
        removedFood = dailyLog.getEntries().get(index).getFood();
        removedServings = dailyLog.getEntries().get(index).getServings();
        dailyLog.removeFood(index);
        executed = true; // Mark as executed
    }

    @Override
    public void undo() {
        // Only restore if execute() was previously called
        if (executed && removedFood != null) {
            dailyLog.addFood(removedFood, removedServings);
        }
    }
}

