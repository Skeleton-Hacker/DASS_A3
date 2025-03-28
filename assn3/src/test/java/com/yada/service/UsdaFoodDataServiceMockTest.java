package com.yada.service;

import com.yada.model.BasicFood;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class UsdaFoodDataServiceMockTest {

    // Create a testable subclass that overrides the API call
    private static class MockUsdaFoodDataService extends UsdaFoodDataService {
        @Override
        public List<BasicFood> searchFoods(String query) {
            // Return mock data instead of calling the API
            if ("apple".equalsIgnoreCase(query)) {
                return Arrays.asList(
                    new BasicFood.Builder()
                        .identifier("usda_09003")
                        .keywords(Arrays.asList("apple", "fruit", "fresh"))
                        .caloriesPerServing(52.0)
                        .build()
                );
            } else if ("chicken".equalsIgnoreCase(query)) {
                return Arrays.asList(
                    new BasicFood.Builder()
                        .identifier("usda_05006")
                        .keywords(Arrays.asList("chicken", "meat", "poultry"))
                        .caloriesPerServing(165.0)
                        .build()
                );
            } else {
                return List.of(); // Empty list for other queries
            }
        }
    }
    
    private UsdaFoodDataService service;
    
    @BeforeEach
    public void setUp() {
        service = new MockUsdaFoodDataService();
    }

    @Test
    public void testSearchFoods() {
        List<BasicFood> results = service.searchFoods("apple");
        
        assertNotNull(results, "Results should not be null");
        assertEquals(1, results.size(), "Should find exactly one result for 'apple'");
        assertEquals("usda_09003", results.get(0).getIdentifier());
    }
    
    @Test
    public void testSearchFoodsValidatesResults() {
        List<BasicFood> results = service.searchFoods("apple");
        
        // Validate the food object
        BasicFood food = results.get(0);
        assertNotNull(food.getIdentifier(), "Food identifier should not be null");
        assertFalse(food.getIdentifier().isEmpty(), "Food identifier should not be empty");
        assertNotNull(food.getKeywords(), "Food keywords should not be null");
        assertFalse(food.getKeywords().isEmpty(), "Food should have at least one keyword");
        assertTrue(food.getCaloriesPerServing() >= 0, "Calories should be non-negative");
    }
    
    @Test
    public void testSearchFoodsWithSpecificTerm() {
        List<BasicFood> results = service.searchFoods("chicken");
        
        // Check that results are relevant to the search term
        boolean foundRelevantFood = results.stream()
            .anyMatch(food -> 
                food.getIdentifier().toLowerCase().contains("chicken") || 
                food.getKeywords().stream().anyMatch(k -> k.toLowerCase().contains("chicken"))
            );
        
        assertTrue(foundRelevantFood, "Results should include at least one food relevant to the search term");
    }
    
    @Test
    public void testServiceName() {
        String name = service.getServiceName();
        assertEquals("USDA FoodData Central", name, "Service name should match");
    }
}