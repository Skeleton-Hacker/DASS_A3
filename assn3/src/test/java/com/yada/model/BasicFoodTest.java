package com.yada.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BasicFoodTest {
    
    private BasicFood apple;
    private BasicFood emptyFood;
    
    @BeforeEach
    public void setUp() {
        // Create a typical basic food
        apple = new BasicFood.Builder()
            .identifier("apple")
            .keywords(Arrays.asList("fruit", "snack", "healthy"))
            .caloriesPerServing(95.0)
            .build();
            
        // Create a basic food with minimal data
        emptyFood = new BasicFood.Builder()
            .identifier("empty")
            .keywords(Arrays.asList())
            .caloriesPerServing(0.0)
            .build();
    }
    
    @Test
    public void testGetIdentifier() {
        assertEquals("apple", apple.getIdentifier(), "Identifier should match the builder input");
        assertEquals("empty", emptyFood.getIdentifier(), "Identifier should match the builder input");
    }
    
    @Test
    public void testGetKeywords() {
        List<String> expectedKeywords = Arrays.asList("fruit", "snack", "healthy");
        assertEquals(expectedKeywords, apple.getKeywords(), "Keywords should match the builder input");
        assertTrue(emptyFood.getKeywords().isEmpty(), "Keywords should be empty");
    }
    
    @Test
    public void testGetCaloriesPerServing() {
        assertEquals(95.0, apple.getCaloriesPerServing(), 0.001, "Calories should match the builder input");
        assertEquals(0.0, emptyFood.getCaloriesPerServing(), 0.001, "Calories should be zero");
    }
    
    @Test
    public void testBuilderNullIdentifier() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new BasicFood.Builder()
                .identifier(null)
                .keywords(Arrays.asList("test"))
                .caloriesPerServing(100.0)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Identifier cannot be null or empty"));
    }
    
    @Test
    public void testBuilderEmptyIdentifier() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new BasicFood.Builder()
                .identifier("")
                .keywords(Arrays.asList("test"))
                .caloriesPerServing(100.0)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Identifier cannot be null or empty"));
    }
    
    @Test
    public void testBuilderNullKeywords() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new BasicFood.Builder()
                .identifier("test")
                .keywords(null)
                .caloriesPerServing(100.0)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Keywords cannot be null"));
    }
    
    @Test
    public void testBuilderNegativeCalories() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new BasicFood.Builder()
                .identifier("test")
                .keywords(Arrays.asList("test"))
                .caloriesPerServing(-10.0)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Calories cannot be negative"));
    }
    
    @Test
    public void testEquals() {
        // Same values as apple
        BasicFood apple2 = new BasicFood.Builder()
            .identifier("apple")
            .keywords(Arrays.asList("fruit", "snack", "healthy"))
            .caloriesPerServing(95.0)
            .build();
            
        // Different values
        BasicFood orange = new BasicFood.Builder()
            .identifier("orange")
            .keywords(Arrays.asList("fruit", "citrus"))
            .caloriesPerServing(45.0)
            .build();
            
        assertEquals(apple, apple, "Food should equal itself");
        assertEquals(apple, apple2, "Foods with same data should be equal");
        assertNotEquals(apple, orange, "Foods with different data should not be equal");
        assertNotEquals(apple, null, "Food should not equal null");
        assertNotEquals(apple, "string", "Food should not equal different type");
    }
    
    @Test
    public void testHashCode() {
        // Same values as apple
        BasicFood apple2 = new BasicFood.Builder()
            .identifier("apple")
            .keywords(Arrays.asList("fruit", "snack", "healthy"))
            .caloriesPerServing(95.0)
            .build();
            
        assertEquals(apple.hashCode(), apple2.hashCode(), "Hash codes should be equal for equal objects");
    }
}