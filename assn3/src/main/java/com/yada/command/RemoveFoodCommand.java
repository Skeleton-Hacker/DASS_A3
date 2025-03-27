package com.yada.command;

import com.yada.model.DailyLog;
import com.yada.model.Food;

public class RemoveFoodCommand implements UndoableCommand {
    private DailyLog dailyLog;
    private Food food;
    private double servings;

    public RemoveFoodCommand(DailyLog dailyLog, Food food, double servings) {
        this.dailyLog = dailyLog;
        this.food = food;
        this.servings = servings;
    }

    @Override
    public void execute() {
        dailyLog.removeFood(food);
    }

    @Override
    public void undo() {
        dailyLog.addFood(food, servings);
    }
}

