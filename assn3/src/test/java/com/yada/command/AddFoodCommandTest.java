package com.yada.command;

import com.yada.model.BasicFood;
import com.yada.model.DailyLog;
import com.yada.model.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class AddFoodCommandTest {

    private DailyLog log;
    private Food food;
    private BasicFood apple;
    private AddFoodCommand command;
    
    @BeforeEach
    public void setUp() {
        log = new DailyLog(LocalDate.now());
        food = new BasicFood.Builder()
            .identifier("apple")
            .keywords(Arrays.asList("fruit", "snack"))
            .caloriesPerServing(95.0)
            .build();
        apple = new BasicFood.Builder()
            .identifier("apple")
            .keywords(Arrays.asList("fruit", "snack"))
            .caloriesPerServing(95.0)
            .build();
        command = new AddFoodCommand(log, food, 1.5);
    }
    
    @Test
    public void testExecute() {
        // Initially, log should be empty
        assertTrue(log.getEntries().isEmpty(), "Log should initially be empty");
        
        // Execute the command
        command.execute();
        
        // Check that food was added to the log
        assertEquals(1, log.getEntries().size(), "Log should have one entry after execute");
        assertEquals(food, log.getEntries().get(0).getFood(), "Log entry should contain the added food");
        assertEquals(1.5, log.getEntries().get(0).getServings(), 0.001, "Log entry should have correct servings");
    }
    
    @Test
    public void testUndo() {
        // Execute the command
        command.execute();
        
        // Undo the command
        command.undo();
        
        // Check that food was removed from the log
        assertTrue(log.getEntries().isEmpty(), "Log should be empty after undo");
    }
    
    /**
     * This test used to expect multiple entries, but now we have one merged entry with increased servings.
     */
    @Test
    public void testMultipleExecutionsAndUndos() {
        AddFoodCommand cmd1 = new AddFoodCommand(log, apple, 1.0);
        AddFoodCommand cmd2 = new AddFoodCommand(log, apple, 1.5);

        // Execute first command
        cmd1.execute();
        assertEquals(1, log.getEntries().size(), "After first addition, 1 entry");

        // Execute second command with same food
        cmd2.execute();
        // Now merged into the single existing entry
        assertEquals(1, log.getEntries().size(), "Should still have 1 entry, merged");
        assertEquals(2.5, log.getEntries().get(0).getServings(), 0.001, "Servings sum up to 2.5");

        // Undo the second command
        cmd2.undo();
        assertEquals(1, log.getEntries().size(), "Still have 1 entry after undo");
        // After undo of the second add, servings go back to original
        assertEquals(1.0, log.getEntries().get(0).getServings(), 0.001, "Servings revert to 1.0");

        // Undo the first command
        cmd1.undo();
        // Now no entries left
        assertTrue(log.getEntries().isEmpty(), "All additions undone, no entries left");
    }
    
    @Test
    public void testUndoWithoutExecute() {
        // Undo without executing first
        command.undo();
        
        // This should not change the log or cause errors
        assertTrue(log.getEntries().isEmpty(), "Log should still be empty");
    }
    
    @Test
    public void testConstructorWithNullLog() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new AddFoodCommand(null, food, 1.0);
        });
        
        assertTrue(exception.getMessage().contains("DailyLog cannot be null"));
    }
    
    @Test
    public void testConstructorWithNullFood() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new AddFoodCommand(log, null, 1.0);
        });
        
        assertTrue(exception.getMessage().contains("Food cannot be null"));
    }
    
    @Test
    public void testConstructorWithNegativeServings() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new AddFoodCommand(log, food, -1.0);
        });
        
        assertTrue(exception.getMessage().contains("Servings must be positive"));
    }
    
    @Test
    public void testConstructorWithZeroServings() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new AddFoodCommand(log, food, 0.0);
        });
        
        assertTrue(exception.getMessage().contains("Servings must be positive"));
    }
}

