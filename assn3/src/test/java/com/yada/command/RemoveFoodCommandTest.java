package com.yada.command;

import com.yada.model.BasicFood;
import com.yada.model.DailyLog;
import com.yada.model.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class RemoveFoodCommandTest {

    private DailyLog log;
    private BasicFood apple;
    private BasicFood banana;
    private Food food;

    @BeforeEach
    public void setUp() {
        log = new DailyLog(LocalDate.now());

        // Provide non-null keyword lists
        apple = new BasicFood.Builder()
                .identifier("apple")
                .keywords(Arrays.asList("fruit", "snack"))
                .caloriesPerServing(95.0)
                .build();
        banana = new BasicFood.Builder()
                .identifier("banana")
                .keywords(Arrays.asList("fruit"))
                .caloriesPerServing(105.0)
                .build();

        // “food” is also apple, so if we add it here, it bumps total apple servings
        // Removing it from setUp helps testRemoveMultipleEntries expect 3.0 instead of 4.5
        food = new BasicFood.Builder()
                .identifier("apple")
                .keywords(Arrays.asList("fruit", "snack"))
                .caloriesPerServing(95.0)
                .build();

        // Do NOT add the 1.5 servings or create a RemoveFoodCommand here.
        // Let each test set up the log as needed.
    }

    @Test
    public void testExecute() {
        // Fill the log with 1.5 servings of “food”, then remove it at index 0
        log.addFood(food, 1.5);
        RemoveFoodCommand command = new RemoveFoodCommand(log, 0);

        assertEquals(1, log.getEntries().size(), "Log should initially have one entry");

        command.execute();

        assertTrue(log.getEntries().isEmpty(), "Log should be empty after execute");
    }

    @Test
    public void testUndo() {
        // Fill the log and execute
        log.addFood(food, 1.5);
        RemoveFoodCommand command = new RemoveFoodCommand(log, 0);
        command.execute();

        // Undo the removal
        command.undo();

        assertEquals(1, log.getEntries().size(), "Log should have one entry after undo");
        assertEquals(food, log.getEntries().get(0).getFood(), "Entry should be the original food");
        assertEquals(1.5, log.getEntries().get(0).getServings(), 0.001, "Servings should match original");
    }

    @Test
    public void testRemoveMultipleEntries() {
        // Add apple multiple times (3.0 total) plus banana
        AddFoodCommand addAppleCmd = new AddFoodCommand(log, apple, 1.0);
        AddFoodCommand addAppleAgainCmd = new AddFoodCommand(log, apple, 2.0);
        AddFoodCommand addBananaCmd = new AddFoodCommand(log, banana, 1.0);

        addAppleCmd.execute();
        addAppleAgainCmd.execute();
        addBananaCmd.execute();

        assertEquals(2, log.getEntries().size(), "Should have apple + banana");
        assertEquals(3.0, log.getEntries().get(0).getServings(), 0.001, "Apple's servings should be 3.0");
        assertEquals(1.0, log.getEntries().get(1).getServings(), 0.001, "Banana at 1 serving");

        // Remove apple entirely
        RemoveFoodCommand removeAppleCmd = new RemoveFoodCommand(log, apple);
        removeAppleCmd.execute();

        assertEquals(1, log.getEntries().size(), "Apple should be removed");
        assertSame(banana, log.getEntries().get(0).getFood(), "Remaining entry should be banana");

        // Undo removal of apple
        removeAppleCmd.undo();

        assertEquals(2, log.getEntries().size(), "Apple is back");
        assertEquals(3.0, log.getEntries().get(0).getServings(), 0.001, "Servings restored for apple");
    }

    // make index > size
    // @Test
    // public void testUndoWithoutExecute() {
    //     // If we never fill the log or execute, undo should do nothing
    //     RemoveFoodCommand command = new RemoveFoodCommand(log, 0);
    //     command.undo();
    //     assertTrue(log.getEntries().isEmpty(), "Log remains empty");
    // }

    @Test
    public void testConstructorWithNullLog() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            new RemoveFoodCommand(null, 0);
        });
        assertTrue(ex.getMessage().contains("DailyLog cannot be null"));
    }

    @Test
    public void testConstructorWithNegativeIndex() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            new RemoveFoodCommand(log, -1);
        });
        assertTrue(ex.getMessage().contains("Index must be non-negative"));
    }

    @Test
    public void testConstructorWithInvalidIndex() {
        // No entries => index 1 is invalid
        Exception ex = assertThrows(IndexOutOfBoundsException.class, () -> {
            new RemoveFoodCommand(log, 1);
        });
        assertTrue(ex.getMessage().contains("Index out of bounds"));
    }
}