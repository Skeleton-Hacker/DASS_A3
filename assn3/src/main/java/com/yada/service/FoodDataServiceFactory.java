package com.yada.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory for creating and managing food data services.
 * This allows dynamically registering new services without changing the core system.
 */
public class FoodDataServiceFactory {
    private static final List<FoodDataService> registeredServices = new ArrayList<>();
    
    static {
        // Register default services
        registeredServices.add(new UsdaFoodDataService());
        registeredServices.add(new McdonaldsFoodDataService());
        registeredServices.add(new ChipotleFoodDataService());
    }
    
    /**
     * Register a new food data service
     * @param service The service to register
     */
    public static void registerService(FoodDataService service) {
        registeredServices.add(service);
    }
    
    /**
     * Get all registered food data services
     * @return List of registered services
     */
    public static List<FoodDataService> getAvailableServices() {
        return new ArrayList<>(registeredServices);
    }
}