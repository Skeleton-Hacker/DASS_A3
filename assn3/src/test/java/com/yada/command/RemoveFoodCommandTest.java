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
    private RemoveFoodCommand command;

    @BeforeEach
    public void setUp() {
        log = new DailyLog(LocalDate.now());
        apple = new BasicFood.Builder()
                .identifier("apple")
                .caloriesPerServing(95.0)
                .build();
        banana = new BasicFood.Builder()
                .identifier("banana")
                .caloriesPerServing(105.0)
                .build();
        food = new BasicFood.Builder()
            .identifier("apple")
            .keywords(Arrays.asList("fruit", "snack"))
            .caloriesPerServing(95.0)
            .build();

        // Add food to log first
        log.addFood(food, 1.5);

        // Create command to remove the first entry
        command = new RemoveFoodCommand(log, 0);
    }

    @Test
    public void testExecute() {
        // Initially, log should have one entry
        assertEquals(1, log.getEntries().size(), "Log should initially have one entry");

        // Execute the command
        command.execute();

        // Check that food was removed from the log
        assertTrue(log.getEntries().isEmpty(), "Log should be empty after execute");
    }

    @Test
    public void testUndo() {
        // Execute the command
        command.execute();

        // Undo the command
        command.undo();

        // Check that food was added back to the log
        assertEquals(1, log.getEntries().size(), "Log should have one entry after undo");
        assertEquals(food, log.getEntries().get(0).getFood(), "Log entry should contain the original food");
        assertEquals(1.5, log.getEntries().get(0).getServings(), 0.001, "Log entry should have correct servings");
    }

    /**
     * Previously expected multiple entries for multiple adds of the same food.
     * Now we test removing partial servings or the entire entry, depending on your RemoveFoodCommand logic.
     */
    @Test
    public void testRemoveMultipleEntries() {
        // Add two foods
        AddFoodCommand addAppleCmd = new AddFoodCommand(log, apple, 1.0);
        AddFoodCommand addAppleAgainCmd = new AddFoodCommand(log, apple, 2.0);
        AddFoodCommand addBananaCmd = new AddFoodCommand(log, banana, 1.0);

        addAppleCmd.execute();        // merges apple into single entry with 1 serving
        addAppleAgainCmd.execute();   // merges apple up to 3 servings total
        addBananaCmd.execute();       // new entry for banana

        assertEquals(2, log.getEntries().size(), "Should have 2 distinct foods (apple, banana)");
        assertEquals(3.0, log.getEntries().get(0).getServings(), 0.001, "Apple's servings are 3.0 total");
        assertEquals(1.0, log.getEntries().get(1).getServings(), 0.001, "Banana at 1 serving");

        // Now remove the entire apple entry
        RemoveFoodCommand removeAppleCmd = new RemoveFoodCommand(log, apple);
        removeAppleCmd.execute();

        // We expect one entry left for banana
        assertEquals(1, log.getEntries().size(), "Should remove apple completely");
        // And it should be banana
        assertSame(banana, log.getEntries().get(0).getFood());

        // Undo the removal of apple
        removeAppleCmd.undo();
        // Apple should be back with its 3 servings
        assertEquals(2, log.getEntries().size(), "Apple is back");
        assertEquals(3.0, log.getEntries().get(0).getServings(), 0.001, "Servings restored");
    }

    @Test
    public void testUndoWithoutExecute() {
        // Undo without executing first
        command.undo();

        // This should not change the log or cause errors
        assertEquals(1, log.getEntries().size(), "Log should still have one entry");
    }

    @Test
    public void testConstructorWithNullLog() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new RemoveFoodCommand(null, 0);
        });

        assertTrue(exception.getMessage().contains("DailyLog cannot be null"));
    }

    @Test
    public void testConstructorWithNegativeIndex() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new RemoveFoodCommand(log, -1);
        });

        assertTrue(exception.getMessage().contains("Index must be non-negative"));
    }

    @Test
    public void testConstructorWithInvalidIndex() {
        Exception exception = assertThrows(IndexOutOfBoundsException.class, () -> {
            new RemoveFoodCommand(log, 1); // log only has one entry at index 0
        });

        assertTrue(exception.getMessage().contains("Index out of bounds"));
    }
}