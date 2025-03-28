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
    private AddFoodCommand command;
    
    @BeforeEach
    public void setUp() {
        log = new DailyLog(LocalDate.now());
        food = new BasicFood.Builder()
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
    
    @Test
    public void testMultipleExecutionsAndUndos() {
        // Execute the command twice
        command.execute();
        command.execute();
        
        // Log should have two entries
        assertEquals(2, log.getEntries().size(), "Log should have two entries after executing twice");
        
        // Undo once
        command.undo();
        
        // Log should have one entry
        assertEquals(1, log.getEntries().size(), "Log should have one entry after undoing once");
        
        // Undo again
        command.undo();
        
        // Log should be empty
        assertTrue(log.getEntries().isEmpty(), "Log should be empty after undoing twice");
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

