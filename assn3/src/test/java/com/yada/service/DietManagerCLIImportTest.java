package com.yada.service;

import com.yada.model.BasicFood;
// import com.yada.ui.DietManagerCLI;
import com.yada.database.DatabaseManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
// import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
// import java.util.Scanner;
// import java.lang.reflect.Field;
// import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

public class DietManagerCLIImportTest {
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;
    
    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }
    
    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }
    
    // Instead of testing the full CLI, we'll test just the import food handler directly
    // @Test
    // public void testImportFoodDirectly() throws Exception {
    //     // Create and register a mock food service
    //     FoodDataService mockService = new FoodDataService() {
    //         @Override
    //         public List<BasicFood> searchFoods(String query) {
    //             return Arrays.asList(
    //                 new BasicFood.Builder()
    //                     .identifier("mock_apple")
    //                     .keywords(Arrays.asList("fruit", "fresh"))
    //                     .caloriesPerServing(52.0)
    //                     .build()
    //             );
    //         }
            
    //         @Override
    //         public String getServiceName() {
    //             return "Mock Food Service";
    //         }
    //     };
        
    //     // Register the mock service
    //     FoodDataServiceFactory.registerService(mockService);
        
    //     // Prepare input for just the import food handler
    //     // Input: service selection (1), search term (apple), food selection (1)
    //     String simulatedInput = "1\napple\n1\n";
    //     Scanner mockScanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes()));
        
    //     // Create CLI instance without going through normal initialization
    //     DietManagerCLI cli = new DietManagerCLI();
        
    //     // Use reflection to replace the scanner with our mock
    //     Field scannerField = DietManagerCLI.class.getDeclaredField("scanner");
    //     scannerField.setAccessible(true);
    //     Scanner originalScanner = (Scanner) scannerField.get(cli);
    //     scannerField.set(cli, mockScanner);
        
    //     try {
    //         // Call the import method directly using Method class
    //         Method handleImportFoodMethod = DietManagerCLI.class.getDeclaredMethod("handleImportFood");
    //         handleImportFoodMethod.setAccessible(true);
    //         handleImportFoodMethod.invoke(cli);
            
    //         // Check the output for success messages
    //         String output = outContent.toString();
    //         assertTrue(output.contains("Import Food from Online Database"), 
    //             "Output should show import menu");
    //     } finally {
    //         // Restore the original scanner
    //         scannerField.set(cli, originalScanner);
    //     }
        
    //     // Verify the food was actually imported to the database
    //     DatabaseManager dbManager = DatabaseManager.getInstance();
    //     assertNotNull(dbManager.findFoodById("mock_apple"), 
    //         "The mock apple should have been added to the database");
    // }
    
    @Test
    public void testFoodServiceRegistrationAndSearch() {
        // Create a mock food service
        FoodDataService mockService = new FoodDataService() {
            @Override
            public List<BasicFood> searchFoods(String query) {
                if (query != null && query.equalsIgnoreCase("apple")) {
                    return Arrays.asList(
                        new BasicFood.Builder()
                            .identifier("mock_apple")
                            .keywords(Arrays.asList("fruit", "fresh"))
                            .caloriesPerServing(52.0)
                            .build()
                    );
                }
                return new ArrayList<>();
            }
            
            @Override
            public String getServiceName() {
                return "Mock Food Service";
            }
        };
        
        // Register the mock service
        FoodDataServiceFactory.registerService(mockService);
        
        // Verify service was registered
        List<FoodDataService> services = FoodDataServiceFactory.getAvailableServices();
        assertTrue(services.stream().anyMatch(s -> "Mock Food Service".equals(s.getServiceName())), 
                  "Mock service should be registered");
        
        // Test the search functionality directly
        List<BasicFood> results = mockService.searchFoods("apple");
        assertFalse(results.isEmpty(), "Should find results for 'apple'");
        assertEquals("mock_apple", results.get(0).getIdentifier(), "Should find the mock apple");
        
        // Test adding the food to the database
        DatabaseManager dbManager = DatabaseManager.getInstance();
        int initialCount = dbManager.getBasicFoods().size();
        dbManager.addBasicFood(results.get(0));
        
        assertEquals(initialCount + 1, dbManager.getBasicFoods().size(), 
                    "Food should be added to database");
        assertNotNull(dbManager.findFoodById("mock_apple"), 
                     "Should find food by ID after adding");
    }
}