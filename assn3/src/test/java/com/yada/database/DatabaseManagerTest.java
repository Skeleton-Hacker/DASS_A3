package com.yada.database;

import com.yada.model.BasicFood;
import com.yada.model.CompositeFood;
import com.yada.model.DailyLog;
import com.yada.model.Food;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseManagerTest {
    
    private static final String DATA_DIR = "data";
    private DatabaseManager dbManager;
    private BasicFood apple;
    private BasicFood banana;
    private CompositeFood fruitSalad;
    
    @BeforeEach
    public void setUp() {
        // Get the singleton instance
        dbManager = DatabaseManager.getInstance();
        
        // Make sure data directory exists
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        
        // Create sample foods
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
    }
    
    @AfterEach
    public void tearDown() {
        // Clean up test data files
        File basicFoodsFile = new File(DATA_DIR + "/basic_foods.csv");
        File compositeFoodsFile = new File(DATA_DIR + "/composite_foods.csv");
        File dailyLogsFile = new File(DATA_DIR + "/daily_logs.csv");
        
        if (basicFoodsFile.exists()) basicFoodsFile.delete();
        if (compositeFoodsFile.exists()) compositeFoodsFile.delete();
        if (dailyLogsFile.exists()) dailyLogsFile.delete();
    }
    
    @Test
    public void testSingleton() {
        DatabaseManager instance1 = DatabaseManager.getInstance();
        DatabaseManager instance2 = DatabaseManager.getInstance();
        
        assertSame(instance1, instance2, "DatabaseManager should be a singleton");
    }
    
    @Test
    public void testAddBasicFood() {
        dbManager.addBasicFood(apple);
        
        List<BasicFood> basicFoods = dbManager.getBasicFoods();
        assertTrue(basicFoods.contains(apple), "BasicFood should be added to the database");
    }
    
    @Test
    public void testAddCompositeFood() {
        // First add the component foods
        dbManager.addBasicFood(apple);
        dbManager.addBasicFood(banana);
        
        // Create a composite food
        fruitSalad = new CompositeFood.Builder()
            .identifier("fruit_salad")
            .keywords(Arrays.asList("dessert", "healthy"))
            .addComponent(apple, 0.5)
            .addComponent(banana, 0.5)
            .build();
            
        dbManager.addCompositeFood(fruitSalad);
        
        List<CompositeFood> compositeFoods = dbManager.getCompositeFoods();
        assertTrue(compositeFoods.contains(fruitSalad), "CompositeFood should be added to the database");
    }
    
    @Test
    public void testFindFoodById() {
        dbManager.addBasicFood(apple);
        
        Food found = dbManager.findFoodById("apple");
        assertNotNull(found, "Should find food by ID");
        assertEquals(apple, found, "Found food should match the added food");
        
        Food notFound = dbManager.findFoodById("nonexistent");
        assertNull(notFound, "Should return null for non-existent food");
    }
    
    @Test
    public void testFindFoodsByKeywords() {
        dbManager.addBasicFood(apple);
        dbManager.addBasicFood(banana);
        
        // Test "ANY" search mode
        List<Food> fruitsAny = dbManager.findFoodsByKeywords(Arrays.asList("fruit"), DatabaseManager.SearchMode.ANY);
        assertEquals(2, fruitsAny.size(), "Should find both fruits with ANY search mode");
        assertTrue(fruitsAny.contains(apple) && fruitsAny.contains(banana), 
                "Found foods should include both apple and banana");
        
        // Test "ALL" search mode
        List<Food> snacksAll = dbManager.findFoodsByKeywords(Arrays.asList("fruit", "snack"), DatabaseManager.SearchMode.ALL);
        assertEquals(1, snacksAll.size(), "Should find only apple with ALL search mode");
        assertTrue(snacksAll.contains(apple), "Found food should be apple");
        
        // Test empty results
        List<Food> noResults = dbManager.findFoodsByKeywords(Arrays.asList("nonexistent"), DatabaseManager.SearchMode.ANY);
        assertTrue(noResults.isEmpty(), "Should return empty list for non-matching keywords");
    }
    
    @Test
    public void testGetDailyLog() {
        LocalDate today = LocalDate.now();
        DailyLog log = dbManager.getDailyLog(today);
        
        assertNotNull(log, "Should create a new daily log if none exists");
        assertEquals(today, log.getDate(), "Log date should match requested date");
        
        // Get the same log again
        DailyLog sameLog = dbManager.getDailyLog(today);
        assertSame(log, sameLog, "Should return the same log instance for the same date");
    }
    
    @Test
    public void testSaveAndLoadDatabase() {
        // Add some foods
        dbManager.addBasicFood(apple);
        dbManager.addBasicFood(banana);
        
        // Add a daily log entry
        LocalDate today = LocalDate.now();
        DailyLog log = dbManager.getDailyLog(today);
        log.addFood(apple, 1.0);
        
        // Save the database
        dbManager.saveDatabase();
        
        // Clear the in-memory database by creating a new instance
        // This is a bit of a hack since we can't directly clear the singleton's state
        try {
            // Use reflection to clear the singleton instance
            java.lang.reflect.Field instance = DatabaseManager.class.getDeclaredField("instance");
            instance.setAccessible(true);
            instance.set(null, null);
            
            // Get a fresh instance which will load from the saved files
            dbManager = DatabaseManager.getInstance();
            
            // Check that everything was loaded properly
            List<BasicFood> basicFoods = dbManager.getBasicFoods();
            assertTrue(basicFoods.size() >= 2, "Basic foods should be loaded from file");
            
            DailyLog loadedLog = dbManager.getDailyLog(today);
            assertFalse(loadedLog.getEntries().isEmpty(), "Daily log entries should be loaded from file");
            
        } catch (Exception e) {
            fail("Exception during singleton reset: " + e.getMessage());
        }
    }
    
    @Test
    public void testHandleInvalidFiles() {
        // Create invalid files to test error handling
        try {
            File basicFoodsFile = new File(DATA_DIR + "/basic_foods.csv");
            File compositeFoodsFile = new File(DATA_DIR + "/composite_foods.csv");
            File dailyLogsFile = new File(DATA_DIR + "/daily_logs.csv");
            
            // Create empty files
            basicFoodsFile.createNewFile();
            compositeFoodsFile.createNewFile();
            dailyLogsFile.createNewFile();
            
            // Reset singleton to force loading from these empty files
            java.lang.reflect.Field instance = DatabaseManager.class.getDeclaredField("instance");
            instance.setAccessible(true);
            instance.set(null, null);
            
            // Get a fresh instance
            dbManager = DatabaseManager.getInstance();
            
            // Should not throw exceptions and should have empty collections
            assertTrue(dbManager.getBasicFoods().isEmpty(), "Should handle empty basic foods file");
            assertTrue(dbManager.getCompositeFoods().isEmpty(), "Should handle empty composite foods file");
            
        } catch (Exception e) {
            fail("DatabaseManager should handle invalid files gracefully: " + e.getMessage());
        }
    }
}