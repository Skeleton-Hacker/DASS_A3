package com.yada.service;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class FoodDataServiceFactoryTest {

    @Test
    public void testGetAvailableServices() {
        List<FoodDataService> services = FoodDataServiceFactory.getAvailableServices();
        assertNotNull(services, "Services list should not be null");
        assertFalse(services.isEmpty(), "Services list should not be empty");
    }
    
    @Test
    public void testRegisterService() {
        int initialCount = FoodDataServiceFactory.getAvailableServices().size();
        
        // Create a mock service
        FoodDataService mockService = new FoodDataService() {
            @Override
            public List<com.yada.model.BasicFood> searchFoods(String query) {
                return List.of();
            }
            
            @Override
            public String getServiceName() {
                return "Mock Service";
            }
        };
        
        // Register the service
        FoodDataServiceFactory.registerService(mockService);
        
        // Check it was added
        List<FoodDataService> services = FoodDataServiceFactory.getAvailableServices();
        assertEquals(initialCount + 1, services.size(), "Service count should increase by 1");
        
        // Check the new service is in the list
        boolean foundMockService = services.stream()
            .anyMatch(s -> "Mock Service".equals(s.getServiceName()));
        assertTrue(foundMockService, "The mock service should be in the list");
    }
}