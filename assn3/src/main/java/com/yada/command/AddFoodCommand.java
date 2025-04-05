package com.yada.command;

import com.yada.model.DailyLog;
import com.yada.model.Food;

public class AddFoodCommand implements Command {
    private final DailyLog dailyLog;
    private final Food food;
    private final double servings;
    private boolean executed;
    
    // Store the old servings if there was already an entry for this Food:
    private double oldServings = 0.0;
    private boolean existedBefore = false;

    public AddFoodCommand(DailyLog dailyLog, Food food, double servings) {
        if (dailyLog == null) throw new IllegalArgumentException("DailyLog cannot be null");
        if (food == null) throw new IllegalArgumentException("Food cannot be null");
        if (servings <= 0) throw new IllegalArgumentException("Servings must be positive");

        this.dailyLog = dailyLog;
        this.food = food;
        this.servings = servings;
    }

    @Override
    public void execute() {
        for (DailyLog.LogEntry entry : dailyLog.getEntries()) {
            if (entry.getFood().equals(food)) {
                existedBefore = true;
                oldServings = entry.getServings();
                break;
            }
        }
        dailyLog.addFood(food, servings);
        executed = true;
    }

    @Override
    public void undo() {
        if (executed) {
            // If it already existed, restore the old servings
            if (existedBefore) {
                for (DailyLog.LogEntry entry : dailyLog.getEntries()) {
                    if (entry.getFood().equals(food)) {
                        entry.setServings(oldServings);
                        // optionally remove if oldServings == 0
                        if (oldServings == 0) {
                            dailyLog.removeFood(food);
                        }
                        break;
                    }
                }
            } else {
                // If it was newly added, remove it entirely
                dailyLog.removeFood(food);
            }
        }
    }
}
