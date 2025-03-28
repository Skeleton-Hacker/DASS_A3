package com.yada.service;

import com.yada.model.BasicFood;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class UsdaFoodDataServiceTest {
    
    private UsdaFoodDataService service;

    @BeforeEach
    public void setUp() {
        service = new UsdaFoodDataService();
        service.setOfflineMode(true);
    }

    // Helper method to check if API is available
    private static boolean isApiConfigured() {
        String apiKey = ApiConfiguration.getProperty("usda.api.key");
        return apiKey != null && !apiKey.isEmpty() && !apiKey.equals("YOUR_API_KEY");
    }

    @Test
    public void testOfflineSearchFoods() {
        // This test uses offline mode from setUp
        List<BasicFood> results = service.searchFoods("apple");
        
        assertNotNull(results, "Results should not be null");
        assertFalse(results.isEmpty(), "Should find at least one result for 'apple'");
    }
    
    @Test
    @EnabledIf("isApiConfigured")
    public void testOnlineSearchFoods() {
        // Temporarily set to online mode for this test
        service.setOfflineMode(false);
        
        List<BasicFood> results = service.searchFoods("apple");
        
        assertNotNull(results, "Results should not be null");
        assertFalse(results.isEmpty(), "Should find at least one result for 'apple'");
    }
    
    @Test
    public void testOfflineSearchFoodsValidatesResults() {
        List<BasicFood> results = service.searchFoods("apple");
        
        assertFalse(results.isEmpty(), "Should find results for 'apple'");
        
        // Validate each returned food object
        for (BasicFood food : results) {
            assertNotNull(food.getIdentifier(), "Food identifier should not be null");
            assertFalse(food.getIdentifier().isEmpty(), "Food identifier should not be empty");
            assertNotNull(food.getKeywords(), "Food keywords should not be null");
            assertFalse(food.getKeywords().isEmpty(), "Food should have at least one keyword");
            assertTrue(food.getCaloriesPerServing() >= 0, "Calories should be non-negative");
        }
    }
    
    @Test
    public void testOfflineSearchFoodsWithSpecificTerm() {
        List<BasicFood> results = service.searchFoods("chicken");
        
        assertFalse(results.isEmpty(), "Should find results for 'chicken'");
        
        // Check that results are relevant to the search term
        boolean foundRelevantFood = false;
        for (BasicFood food : results) {
            if (food.getIdentifier().toLowerCase().contains("chicken") || 
                food.getKeywords().stream().anyMatch(k -> k.toLowerCase().contains("chicken"))) {
                foundRelevantFood = true;
                break;
            }
        }
        
        assertTrue(foundRelevantFood, "Results should include at least one food relevant to the search term");
    }
    
    @Test
    public void testServiceName() {
        String name = service.getServiceName();
        assertEquals("USDA FoodData Central", name, "Service name should match");
    }
    
    @Test
    public void testNullQuery() {
        List<BasicFood> results = service.searchFoods(null);
        assertNotNull(results, "Should handle null query gracefully");
    }
    
    @Test
    public void testEmptyQuery() {
        List<BasicFood> results = service.searchFoods("");
        assertNotNull(results, "Should handle empty query gracefully");
    }
}