package com.yada.command;

import com.yada.model.DailyLog;
import com.yada.model.Food;

public class AddFoodCommand implements UndoableCommand {
    private DailyLog dailyLog;
    private Food food;
    private double servings;

    public AddFoodCommand(DailyLog dailyLog, Food food, double servings) {
        this.dailyLog = dailyLog;
        this.food = food;
        this.servings = servings;
    }

    @Override
    public void execute() {
        dailyLog.addFood(food, servings);
    }

    @Override
    public void undo() {
        dailyLog.removeFood(food);
    }
}
