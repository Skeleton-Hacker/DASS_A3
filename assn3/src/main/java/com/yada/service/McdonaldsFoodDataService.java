package com.yada.service;

import com.yada.model.BasicFood;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Implementation of FoodDataService for McDonald's menu items
 */
public class McdonaldsFoodDataService implements FoodDataService {
    @Override
    public List<BasicFood> searchFoods(String query) {
        // In a real implementation, this would make an API call to McDonald's
        // For this prototype, we'll return mock data
        List<BasicFood> results = new ArrayList<>();
        
        if (query.toLowerCase().contains("burger")) {
            results.add(new BasicFood.Builder()
                .identifier("mcdonalds_big_mac")
                .keywords(Arrays.asList("burger", "fast food"))
                .caloriesPerServing(550.0)
                .build());
        }
        
        return results;
    }
    
    @Override
    public String getServiceName() {
        return "McDonald's Menu";
    }
}