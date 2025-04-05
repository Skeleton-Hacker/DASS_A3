package com.yada.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Arrays;
// import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DailyLogTest {
    
    private LocalDate testDate;
    private BasicFood apple;
    private BasicFood banana;
    private CompositeFood fruitSalad;
    private DailyLog log;
    
    @BeforeEach
    public void setUp() {
        testDate = LocalDate.of(2023, 5, 15);
        
        // Create basic foods
        apple = new BasicFood.Builder()
            .identifier("apple")
            .keywords(Arrays.asList("fruit", "snack"))
            .caloriesPerServing(95.0)
            .build();
            
        banana = new BasicFood.Builder()
            .identifier("banana")
            .keywords(Arrays.asList("fruit", "potassium"))
            .caloriesPerServing(105.0)
            .build();
            
        // Create a composite food
        fruitSalad = new CompositeFood.Builder()
            .identifier("fruit_salad")
            .keywords(Arrays.asList("dessert", "healthy"))
            .addComponent(apple, 0.5)
            .addComponent(banana, 0.5)
            .build();
            
        // Create a daily log for testing
        log = new DailyLog(testDate);
    }
    
    @Test
    public void testGetDate() {
        assertEquals(testDate, log.getDate(), "Date should match constructor input");
    }
    
    @Test
    public void testInitiallyEmpty() {
        assertTrue(log.getEntries().isEmpty(), "New log should have no entries");
        assertEquals(0.0, log.getTotalCalories(), 0.001, "New log should have zero calories");
    }
    
    @Test
    public void testAddBasicFood() {
        log.addFood(apple, 1.0);
        
        assertEquals(1, log.getEntries().size(), "Log should have one entry after adding");
        DailyLog.LogEntry entry = log.getEntries().get(0);
        assertEquals(apple, entry.getFood(), "Entry food should match added food");
        assertEquals(1.0, entry.getServings(), 0.001, "Entry servings should match added servings");
        
        assertEquals(95.0, log.getTotalCalories(), 0.001, "Total calories should match added food");
    }
    
    @Test
    public void testAddCompositeFood() {
        log.addFood(fruitSalad, 2.0);
        
        assertEquals(1, log.getEntries().size(), "Log should have one entry after adding");
        DailyLog.LogEntry entry = log.getEntries().get(0);
        assertEquals(fruitSalad, entry.getFood(), "Entry food should match added food");
        assertEquals(2.0, entry.getServings(), 0.001, "Entry servings should match added servings");
        
        // Expected: (apple (95 * 0.5) + banana (105 * 0.5)) * 2 = 200
        double expectedCalories = ((95.0 * 0.5) + (105.0 * 0.5)) * 2.0;
        assertEquals(expectedCalories, log.getTotalCalories(), 0.001, 
            "Total calories should account for composite food");
    }
    
    @Test
    public void testAddMultipleFoods() {
        log.addFood(apple, 1.0);
        log.addFood(banana, 2.0);
        log.addFood(fruitSalad, 0.5);
        
        assertEquals(3, log.getEntries().size(), "Log should have three entries after adding");
        
        // Expected: apple (95) + banana (105 * 2) + fruit_salad ((95 * 0.5 + 105 * 0.5) * 0.5) = 95 + 210 + 50 = 355
        double expectedCalories = 95.0 + (105.0 * 2.0) + (((95.0 * 0.5) + (105.0 * 0.5)) * 0.5);
        assertEquals(expectedCalories, log.getTotalCalories(), 0.001, 
            "Total calories should sum all entries");
    }
    
    @Test
    public void testRemoveFood() {
        // Add some foods
        log.addFood(apple, 1.0);
        log.addFood(banana, 2.0);
        assertEquals(2, log.getEntries().size(), "Log should have two entries after adding");
        
        // Remove the first one
        log.removeFood(0);
        assertEquals(1, log.getEntries().size(), "Log should have one entry after removing");
        assertEquals(banana, log.getEntries().get(0).getFood(), "Remaining entry should be banana");
        assertEquals(2.0, log.getEntries().get(0).getServings(), 0.001, "Servings should be preserved");
        
        assertEquals(105.0 * 2.0, log.getTotalCalories(), 0.001, 
            "Total calories should be updated after removal");
    }
    
    @Test
    public void testRemoveFoodInvalidIndex() {
        log.addFood(apple, 1.0);
        
        // Test negative index
        assertThrows(IndexOutOfBoundsException.class, () -> log.removeFood(-1));
        
        // Test too large index
        assertThrows(IndexOutOfBoundsException.class, () -> log.removeFood(1));
        
        // Make sure the original entry is still there
        assertEquals(1, log.getEntries().size(), "Log should still have one entry");
    }
    
    @Test
    public void testUpdateServings() {
        log.addFood(apple, 1.0);
        
        // Update servings
        log.updateServings(0, 2.5);
        assertEquals(1, log.getEntries().size(), "Log should still have one entry");
        assertEquals(apple, log.getEntries().get(0).getFood(), "Food should remain the same");
        assertEquals(2.5, log.getEntries().get(0).getServings(), 0.001, "Servings should be updated");
        
        assertEquals(95.0 * 2.5, log.getTotalCalories(), 0.001, 
            "Total calories should be updated with new servings");
    }
    
    @Test
    public void testUpdateServingsInvalidIndex() {
        log.addFood(apple, 1.0);
        
        // Test negative index
        assertThrows(IndexOutOfBoundsException.class, () -> log.updateServings(-1, 2.0));
        
        // Test too large index
        assertThrows(IndexOutOfBoundsException.class, () -> log.updateServings(1, 2.0));
        
        // Make sure the original entry is unchanged
        assertEquals(1.0, log.getEntries().get(0).getServings(), 0.001, "Servings should not change");
    }
    
    @Test
    public void testUpdateServingsInvalidAmount() {
        log.addFood(apple, 1.0);
        
        // Test negative servings
        assertThrows(IllegalArgumentException.class, () -> log.updateServings(0, -1.0));
        
        // Test zero servings
        assertThrows(IllegalArgumentException.class, () -> log.updateServings(0, 0.0));
        
        // Make sure the original entry is unchanged
        assertEquals(1.0, log.getEntries().get(0).getServings(), 0.001, "Servings should not change");
    }
    
    /**
     * Updated test to reflect that repeated additions of the same Food are merged into a single entry.
     */
    @Test
    public void testAddSameFoodMultipleTimes() {
        log.addFood(apple, 1.0);
        log.addFood(apple, 0.5);

        // Expect a single entry with servings merged to 1.5
        assertEquals(1, log.getEntries().size(), "Should merge repeated additions of the same Food");
        assertEquals(1.5, log.getEntries().get(0).getServings(), 0.001, "Servings should be cumulative");
        assertEquals(95.0 * 1.5, log.getTotalCalories(), 0.001, "Total calories should reflect merged servings");
    }

    /**
     * New test checking multiple repeated additions across separate operations.
     */
    @Test
    public void testAddSameFoodMultipleTimesOverMultipleSteps() {
        log.addFood(apple, 1.0);
        log.addFood(apple, 1.0);
        log.addFood(apple, 2.0);

        // Still only one log entry total, with servings added up to 4.0
        assertEquals(1, log.getEntries().size(), "Should maintain a single entry even with multiple repeated additions");
        assertEquals(4.0, log.getEntries().get(0).getServings(), 0.001, "Servings should accumulate correctly");
        assertEquals(95.0 * 4.0, log.getTotalCalories(), 0.001, "Calories should correspond to total merged servings");
    }

    @Test
    public void testAddFoodZeroServings() {
        assertThrows(IllegalArgumentException.class, () -> log.addFood(apple, 0.0));
        assertTrue(log.getEntries().isEmpty(), "Log should remain empty");
    }
    
    @Test
    public void testAddFoodNegativeServings() {
        assertThrows(IllegalArgumentException.class, () -> log.addFood(apple, -1.0));
        assertTrue(log.getEntries().isEmpty(), "Log should remain empty");
    }
    
    @Test
    public void testAddNullFood() {
        assertThrows(IllegalArgumentException.class, () -> log.addFood(null, 1.0));
        assertTrue(log.getEntries().isEmpty(), "Log should remain empty");
    }
    
    @Test
    public void testEqualsAndHashCode() {
        DailyLog log1 = new DailyLog(testDate);
        DailyLog log2 = new DailyLog(testDate);
        DailyLog differentDate = new DailyLog(testDate.plusDays(1));
        
        assertEquals(log1, log2, "Logs with same date should be equal");
        assertNotEquals(log1, differentDate, "Logs with different dates should not be equal");
        assertEquals(log1.hashCode(), log2.hashCode(), "Equal logs should have same hash code");
    }

    @Test
    public void testInvalidDate() {
        // Expect IllegalArgumentException when a null date is passed to the DailyLog constructor.
        assertThrows(IllegalArgumentException.class, () -> new DailyLog(null),
            "Creating a DailyLog with a null date should throw IllegalArgumentException");
    }

    @Test
    public void testFutureDate() {
        LocalDate futureDate = LocalDate.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new DailyLog(futureDate),
            "Creating a DailyLog with a future date should throw IllegalArgumentException");
    }
}