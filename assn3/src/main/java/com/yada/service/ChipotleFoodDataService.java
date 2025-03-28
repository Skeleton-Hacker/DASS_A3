package com.yada.service;

import com.yada.model.BasicFood;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of FoodDataService for Chipotle's nutritional information
 */
public class ChipotleFoodDataService implements FoodDataService {
    private static final String API_URL = "https://api.chipotle.com/nutrition/items"; // Example URL
    
    @Override
    public List<BasicFood> searchFoods(String query) {
        List<BasicFood> results = new ArrayList<>();
        
        try {
            // Create the request
            URI uri = new URI(API_URL);
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestMethod("GET");
            
            // Read response
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String responseJson = reader.lines().collect(Collectors.joining());
                results = parseChipotleResponse(responseJson, query);
            }
            
        } catch (IOException | URISyntaxException e) {
            System.err.println("Error fetching data from Chipotle API: " + e.getMessage());
        }
        
        return results;
    }
    
    private List<BasicFood> parseChipotleResponse(String json, String query) {
        List<BasicFood> results = new ArrayList<>();
        
        // Simplified implementation for demonstration
        // In a real implementation, parse the JSON properly
        
        if (query.toLowerCase().contains("burrito")) {
            results.add(new BasicFood.Builder()
                .identifier("chipotle_steak_burrito")
                .keywords(Arrays.asList("burrito", "steak", "mexican", "chipotle"))
                .caloriesPerServing(950.0)
                .build());
                
            results.add(new BasicFood.Builder()
                .identifier("chipotle_chicken_burrito")
                .keywords(Arrays.asList("burrito", "chicken", "mexican", "chipotle"))
                .caloriesPerServing(880.0)
                .build());
        }
        
        return results;
    }
    
    @Override
    public String getServiceName() {
        return "Chipotle Menu";
    }
}