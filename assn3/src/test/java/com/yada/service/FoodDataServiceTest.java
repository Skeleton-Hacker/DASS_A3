package com.yada.service;

import com.yada.model.BasicFood;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class FoodDataServiceTest {

    @Test
    public void testServiceNameNotEmpty() {
        FoodDataService service = new UsdaFoodDataService();
        assertNotNull(service.getServiceName());
        assertFalse(service.getServiceName().isEmpty(), "Service name should not be empty");
    }
    
    @Test
    public void testSearchFoodsWithNullQuery() {
        FoodDataService service = new UsdaFoodDataService();
        List<BasicFood> results = service.searchFoods(null);
        // Should handle null gracefully
        assertNotNull(results, "Result list should not be null even with null query");
    }
    
    @Test
    public void testSearchFoodsWithEmptyQuery() {
        FoodDataService service = new UsdaFoodDataService();
        List<BasicFood> results = service.searchFoods("");
        // Should handle empty string gracefully
        assertNotNull(results, "Result list should not be null even with empty query");
    }
}