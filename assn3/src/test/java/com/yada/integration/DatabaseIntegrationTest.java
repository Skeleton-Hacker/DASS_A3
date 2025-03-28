package com.yada.integration;

import com.yada.database.DatabaseManager;
import com.yada.model.BasicFood;
import com.yada.model.CompositeFood;
import com.yada.model.DailyLog;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseIntegrationTest {

    private static final String DATA_DIR = "data";

    @AfterEach
    public void tearDown() {
        // Clean up test data files after each test run
        File basicFoodsFile = new File(DATA_DIR + "/basic_foods.csv");
        File compositeFoodsFile = new File(DATA_DIR + "/composite_foods.csv");
        File dailyLogsFile = new File(DATA_DIR + "/daily_logs.csv");

        if (basicFoodsFile.exists()) basicFoodsFile.delete();
        if (compositeFoodsFile.exists()) compositeFoodsFile.delete();
        if (dailyLogsFile.exists()) dailyLogsFile.delete();
    }

    @Test
    public void testSaveAndLoadBasicFoods() {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        
        // Clear any pre-existing basic foods (if functionality exists)
        // Adding a new basic food
        BasicFood apple = new BasicFood.Builder()
                .identifier("apple")
                .keywords(Arrays.asList("fruit"))
                .caloriesPerServing(95.0)
                .build();
        dbManager.addBasicFood(apple);
        
        // Save the database to CSV
        dbManager.saveDatabase();
        
        // Simulate a reload
        dbManager.loadDatabase();
        
        // Check that the basic foods were persisted and loaded successfully
        assertFalse(dbManager.getBasicFoods().isEmpty(), "Basic foods should not be empty after load");
    }

    @Test
    public void testSaveAndLoadCompositeFoodsAndDailyLogs() {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        
        // Add basic food first (need to add this so it can be found when loading the log later)
        BasicFood rice = new BasicFood.Builder()
                .identifier("rice")
                .keywords(Arrays.asList("staple"))
                .caloriesPerServing(130.0)
                .build();
        dbManager.addBasicFood(rice);  // Make sure to add the rice as a basic food
        
        // Add a composite food
        CompositeFood meal = new CompositeFood.Builder()
                .identifier("meal")
                .keywords(Arrays.asList("dinner"))
                .addComponent(rice, 2.0)
                .build();
        dbManager.addCompositeFood(meal);
        
        // Add an entry to today's log
        DailyLog log = dbManager.getDailyLog(LocalDate.now());
        log.addFood(rice, 1.0);
        
        // Save the database
        dbManager.saveDatabase();
        
        // Reset the database to simulate a fresh load
        try {
            // Use reflection to reset the singleton
            java.lang.reflect.Field instance = DatabaseManager.class.getDeclaredField("instance");
            instance.setAccessible(true);
            instance.set(null, null);
            
            // Get a fresh instance
            dbManager = DatabaseManager.getInstance();
        } catch (Exception e) {
            fail("Could not reset database: " + e.getMessage());
        }
        
        // Verify basic foods are loaded (needed for composite foods and log entries)
        assertFalse(dbManager.getBasicFoods().isEmpty(), "Basic foods should be loaded");
        
        // Verify composite foods are loaded 
        assertFalse(dbManager.getCompositeFoods().isEmpty(), "Composite foods should be loaded");
        
        // Verify daily log entries
        DailyLog loadedLog = dbManager.getDailyLog(LocalDate.now());
        assertFalse(loadedLog.getEntries().isEmpty(), "Daily log entries should be loaded");
    }
}