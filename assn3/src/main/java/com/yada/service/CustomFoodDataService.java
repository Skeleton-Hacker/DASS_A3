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

/**
 * Example of how to add a new custom food data service.
 * This demonstrates the extensibility of the design.
 */
public class CustomFoodDataService implements FoodDataService {
    private static final String API_URL = "https://api.example.com/foods";
    private static final String API_KEY = "your_api_key";
    
    @Override
    public List<BasicFood> searchFoods(String query) {
        List<BasicFood> results = new ArrayList<>();
        
        try {
            // Create URI and convert to URL (modern approach)
            URI uri = new URI(API_URL + "?query=" + query);
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("API-Key", API_KEY);
            
            // Read response
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            // For this example, we'll just return a mock item
            results.add(new BasicFood.Builder()
                .identifier("custom_" + query)
                .keywords(Arrays.asList("custom", query))
                .caloriesPerServing(100.0)
                .build());
                
        } catch (IOException | URISyntaxException e) {
            System.err.println("Error fetching data: " + e.getMessage());
        }
        
        return results;
    }
    
    @Override
    public String getServiceName() {
        return "Custom Food Database";
    }
}