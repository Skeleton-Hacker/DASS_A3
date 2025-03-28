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
    private Food food;
    private RemoveFoodCommand command;
    
    @BeforeEach
    public void setUp() {
        log = new DailyLog(LocalDate.now());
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
    
    @Test
    public void testRemoveMultipleEntries() {
        // Add another food entry
        log.addFood(food, 2.0);
        
        // Initially, log should have two entries
        assertEquals(2, log.getEntries().size(), "Log should have two entries");
        
        // Execute the command to remove the first entry
        command.execute();
        
        // Log should have one entry left
        assertEquals(1, log.getEntries().size(), "Log should have one entry after removing first");
        assertEquals(2.0, log.getEntries().get(0).getServings(), 0.001, "Remaining entry should have 2.0 servings");
        
        // Create and execute a command to remove the remaining entry
        RemoveFoodCommand command2 = new RemoveFoodCommand(log, 0);
        command2.execute();
        
        // Log should be empty
        assertTrue(log.getEntries().isEmpty(), "Log should be empty after removing all entries");
        
        // Undo commands in reverse order
        command2.undo();
        command.undo();
        
        // Log should have two entries again
        assertEquals(2, log.getEntries().size(), "Log should have two entries after undoing both removals");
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