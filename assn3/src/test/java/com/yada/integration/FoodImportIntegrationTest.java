package com.yada.integration;

import com.yada.database.DatabaseManager;
import com.yada.model.BasicFood;
import com.yada.service.FoodDataService;
import com.yada.service.FoodDataServiceFactory;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class FoodImportIntegrationTest {

    @Test
    public void testFoodImportFlow() {
        // 1. Get available services
        List<FoodDataService> services = FoodDataServiceFactory.getAvailableServices();
        assertFalse(services.isEmpty(), "Should have at least one food data service");
        
        // 2. Choose the first service
        FoodDataService service = services.get(0);
        
        // 3. Search for a food
        List<BasicFood> results = service.searchFoods("apple");
        
        // Skip the rest if no results
        if (results.isEmpty()) {
            return;
        }
        
        // 4. Select the first result
        BasicFood selectedFood = results.get(0);
        
        // 5. Add to database
        DatabaseManager dbManager = DatabaseManager.getInstance();
        int initialCount = dbManager.getBasicFoods().size();
        dbManager.addBasicFood(selectedFood);
        
        // 6. Verify it was added
        assertEquals(initialCount + 1, dbManager.getBasicFoods().size(), 
            "Basic food count should increase by 1");
        
        // 7. Verify we can find it
        assertNotNull(dbManager.findFoodById(selectedFood.getIdentifier()),
            "Should be able to find the added food by ID");
    }
}