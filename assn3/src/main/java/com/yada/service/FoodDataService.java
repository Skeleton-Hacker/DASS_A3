package com.yada.service;

import com.yada.model.BasicFood;
import java.util.List;

/**
 * Interface for food data services that can fetch food information
 * from various external sources.
 */
public interface FoodDataService {
    /**
     * Searches for foods by name or identifier
     * @param query The search term
     * @return List of found foods
     */
    List<BasicFood> searchFoods(String query);
    
    /**
     * Gets the name of the service (e.g., "USDA Database", "McDonald's API")
     * @return Name of the service
     */
    String getServiceName();
}