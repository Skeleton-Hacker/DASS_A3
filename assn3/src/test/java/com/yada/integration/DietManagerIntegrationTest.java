package com.yada.integration;

import com.yada.database.DatabaseManager;
import com.yada.model.BasicFood;
import com.yada.model.CompositeFood;
import com.yada.model.DailyLog;
// import com.yada.ui.DietManagerCLI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class DietManagerIntegrationTest {
    
    private static final String DATA_DIR = "data";
    private final PrintStream standardOut = System.out;
    private final InputStream standardIn = System.in;
    private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();
    
    @BeforeEach
    public void setUp() {
        // Create data directory if it doesn't exist
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        
        // Redirect System.out to capture output
        System.setOut(new PrintStream(outputStreamCaptor));
    }
    
    @AfterEach
    public void tearDown() {
        // Clean up test data files after each integration test run
        File basicFoodsFile = new File(DATA_DIR + "/basic_foods.csv");
        File compositeFoodsFile = new File(DATA_DIR + "/composite_foods.csv");
        File dailyLogsFile = new File(DATA_DIR + "/daily_logs.csv");
        
        if (basicFoodsFile.exists()) basicFoodsFile.delete();
        if (compositeFoodsFile.exists()) compositeFoodsFile.delete();
        if (dailyLogsFile.exists()) dailyLogsFile.delete();
        
        // Reset System.out and System.in
        System.setOut(standardOut);
        System.setIn(standardIn);
    }
    
    @Test
    public void testEndToEndWorkflow() {
        // Initialize DatabaseManager and add foods
        DatabaseManager dbManager = DatabaseManager.getInstance();
        
        // Create and add basic food entries
        BasicFood apple = new BasicFood.Builder()
                .identifier("apple")
                .keywords(Arrays.asList("fruit", "snack"))
                .caloriesPerServing(95.0)
                .build();
        BasicFood banana = new BasicFood.Builder()
                .identifier("banana")
                .keywords(Arrays.asList("fruit"))
                .caloriesPerServing(105.0)
                .build();
        dbManager.addBasicFood(apple);
        dbManager.addBasicFood(banana);
        
        // Create and add a composite food
        CompositeFood fruitSalad = new CompositeFood.Builder()
                .identifier("fruit_salad")
                .keywords(Arrays.asList("dessert", "healthy"))
                .addComponent(apple, 0.5)
                .addComponent(banana, 0.5)
                .build();
        dbManager.addCompositeFood(fruitSalad);
        
        // Retrieve today's log and add foods
        DailyLog log = dbManager.getDailyLog(LocalDate.now());
        log.addFood(apple, 1.0);
        log.addFood(banana, 2.0);
        log.addFood(fruitSalad, 1.0);
        
        // Save the database
        dbManager.saveDatabase();
        
        // Simulate reloading the application by reloading the database
        dbManager.loadDatabase();
        
        // Validate that foods exist after load
        assertFalse(dbManager.getBasicFoods().isEmpty(), "Basic foods should exist after load");
        assertFalse(dbManager.getCompositeFoods().isEmpty(), "Composite foods should exist after load");
        
        DailyLog reloadedLog = dbManager.getDailyLog(LocalDate.now());
        assertFalse(reloadedLog.getEntries().isEmpty(), "Daily log should have entries after load");
    }
}