package com.yada.command;

import com.yada.model.DailyLog;
import com.yada.model.Food;
import java.util.Stack;

public class AddFoodCommand implements Command {
    private final DailyLog dailyLog;
    private final Food food;
    private final double servings;
    private final Stack<Integer> addedIndexes = new Stack<>(); // Track each addition

    public AddFoodCommand(DailyLog dailyLog, Food food, double servings) {
        if (dailyLog == null) {
            throw new IllegalArgumentException("DailyLog cannot be null");
        }
        if (food == null) {
            throw new IllegalArgumentException("Food cannot be null");
        }
        if (servings <= 0) {
            throw new IllegalArgumentException("Servings must be positive");
        }
        this.dailyLog = dailyLog;
        this.food = food;
        this.servings = servings;
    }

    @Override
    public void execute() {
        dailyLog.addFood(food, servings);
        addedIndexes.push(dailyLog.getEntries().size() - 1);
    }

    @Override
    public void undo() {
        // Undo for each previous execute
        if (!addedIndexes.isEmpty()) {
            int index = addedIndexes.pop();
            if (index >= 0 && index < dailyLog.getEntries().size()) {
                dailyLog.removeFood(index);
            }
        }
    }
}
