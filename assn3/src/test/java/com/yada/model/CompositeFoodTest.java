package com.yada.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CompositeFoodTest {
    
    private BasicFood rice;
    private BasicFood beans;
    private BasicFood chicken;
    private CompositeFood burritoBowl;
    private CompositeFood emptyFood;
    private CompositeFood nestedFood;
    
    @BeforeEach
    public void setUp() {
        // Create basic foods
        rice = new BasicFood.Builder()
            .identifier("rice")
            .keywords(Arrays.asList("grain", "staple"))
            .caloriesPerServing(130.0)
            .build();
            
        beans = new BasicFood.Builder()
            .identifier("beans")
            .keywords(Arrays.asList("protein", "vegetarian"))
            .caloriesPerServing(120.0)
            .build();
            
        chicken = new BasicFood.Builder()
            .identifier("chicken")
            .keywords(Arrays.asList("protein", "meat"))
            .caloriesPerServing(165.0)
            .build();
        
        // Create a typical composite food
        burritoBowl = new CompositeFood.Builder()
            .identifier("burrito_bowl")
            .keywords(Arrays.asList("lunch", "dinner", "mexican"))
            .addComponent(rice, 1.0)
            .addComponent(beans, 0.5)
            .addComponent(chicken, 0.75)
            .build();
            
        // Create an empty composite food
        emptyFood = new CompositeFood.Builder()
            .identifier("empty_composite")
            .keywords(Arrays.asList("test"))
            .build();
            
        // Create a composite food that includes another composite food
        CompositeFood sideDish = new CompositeFood.Builder()
            .identifier("side_dish")
            .keywords(Arrays.asList("side", "small"))
            .addComponent(rice, 0.5)
            .addComponent(beans, 0.25)
            .build();
            
        nestedFood = new CompositeFood.Builder()
            .identifier("meal_with_side")
            .keywords(Arrays.asList("dinner", "combo"))
            .addComponent(chicken, 1.0)
            .addComponent(sideDish, 1.0)
            .build();
    }
    
    @Test
    public void testGetIdentifier() {
        assertEquals("burrito_bowl", burritoBowl.getIdentifier(), "Identifier should match the builder input");
        assertEquals("empty_composite", emptyFood.getIdentifier(), "Identifier should match the builder input");
    }
    
    @Test
    public void testGetKeywords() {
        List<String> expectedKeywords = Arrays.asList("lunch", "dinner", "mexican");
        assertEquals(expectedKeywords, burritoBowl.getKeywords(), "Keywords should match the builder input");
        assertEquals(Arrays.asList("test"), emptyFood.getKeywords(), "Keywords should match the builder input");
    }
    
    @Test
    public void testGetComponents() {
        List<CompositeFood.FoodComponent> components = burritoBowl.getComponents();
        assertEquals(3, components.size(), "Should have 3 components");
        
        // Check each component
        assertEquals(rice, components.get(0).getFood(), "First component should be rice");
        assertEquals(1.0, components.get(0).getServings(), 0.001, "Rice should have 1.0 servings");
        
        assertEquals(beans, components.get(1).getFood(), "Second component should be beans");
        assertEquals(0.5, components.get(1).getServings(), 0.001, "Beans should have 0.5 servings");
        
        assertEquals(chicken, components.get(2).getFood(), "Third component should be chicken");
        assertEquals(0.75, components.get(2).getServings(), 0.001, "Chicken should have 0.75 servings");
        
        // Check empty food
        assertTrue(emptyFood.getComponents().isEmpty(), "Empty food should have no components");
    }
    
    @Test
    public void testGetCaloriesPerServing() {
        // Expected: rice (130) + beans (120 * 0.5) + chicken (165 * 0.75) = 283.75
        double expectedCalories = 130.0 + (120.0 * 0.5) + (165.0 * 0.75);
        assertEquals(expectedCalories, burritoBowl.getCaloriesPerServing(), 0.001, 
            "Calories should be the sum of component calories");
        
        assertEquals(0.0, emptyFood.getCaloriesPerServing(), 0.001, 
            "Empty food should have zero calories");
    }
    
    @Test
    public void testNestedCompositeFood() {
        // Expected: chicken (165) + side_dish (rice (130 * 0.5) + beans (120 * 0.25)) = 165 + 65 + 30 = 260
        double expectedCalories = 165.0 + (130.0 * 0.5) + (120.0 * 0.25);
        assertEquals(expectedCalories, nestedFood.getCaloriesPerServing(), 0.001,
            "Nested composite food should calculate calories correctly");
    }
    
    @Test
    public void testAddComponent() {
        CompositeFood food = new CompositeFood.Builder()
            .identifier("test_food")
            .keywords(Arrays.asList("test"))
            .build();
            
        // Initially empty
        assertTrue(food.getComponents().isEmpty(), "Should start with no components");
        
        // Add a component
        food.addComponent(rice, 1.0);
        assertEquals(1, food.getComponents().size(), "Should have 1 component after adding");
        assertEquals(rice, food.getComponents().get(0).getFood(), "Component should be rice");
        
        // Add another component
        food.addComponent(beans, 0.5);
        assertEquals(2, food.getComponents().size(), "Should have 2 components after adding again");
        assertEquals(beans, food.getComponents().get(1).getFood(), "Second component should be beans");
    }
    
    @Test
    public void testBuilderNullIdentifier() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new CompositeFood.Builder()
                .identifier(null)
                .keywords(Arrays.asList("test"))
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Identifier cannot be null or empty"));
    }
    
    @Test
    public void testBuilderEmptyIdentifier() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new CompositeFood.Builder()
                .identifier("")
                .keywords(Arrays.asList("test"))
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Identifier cannot be null or empty"));
    }
    
    @Test
    public void testBuilderNullKeywords() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new CompositeFood.Builder()
                .identifier("test")
                .keywords(null)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Keywords cannot be null"));
    }
    
    @Test
    public void testBuilderNullComponent() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new CompositeFood.Builder()
                .identifier("test")
                .keywords(Arrays.asList("test"))
                .addComponent(null, 1.0)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Component food cannot be null"));
    }
    
    @Test
    public void testBuilderNegativeServings() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new CompositeFood.Builder()
                .identifier("test")
                .keywords(Arrays.asList("test"))
                .addComponent(rice, -1.0)
                .build();
        });
        
        assertTrue(exception.getMessage().contains("Servings cannot be negative"));
    }
    
    @Test
    public void testEquals() {
        // Same values as burritoBowl
        CompositeFood burritoBowl2 = new CompositeFood.Builder()
            .identifier("burrito_bowl")
            .keywords(Arrays.asList("lunch", "dinner", "mexican"))
            .addComponent(rice, 1.0)
            .addComponent(beans, 0.5)
            .addComponent(chicken, 0.75)
            .build();
            
        // Different values
        CompositeFood differentBowl = new CompositeFood.Builder()
            .identifier("different_bowl")
            .keywords(Arrays.asList("lunch"))
            .addComponent(rice, 1.0)
            .build();
            
        assertEquals(burritoBowl, burritoBowl, "Food should equal itself");
        assertEquals(burritoBowl, burritoBowl2, "Foods with same data should be equal");
        assertNotEquals(burritoBowl, differentBowl, "Foods with different data should not be equal");
        assertNotEquals(burritoBowl, null, "Food should not equal null");
        assertNotEquals(burritoBowl, "string", "Food should not equal different type");
    }
    
    @Test
    public void testHashCode() {
        // Same values as burritoBowl
        CompositeFood burritoBowl2 = new CompositeFood.Builder()
            .identifier("burrito_bowl")
            .keywords(Arrays.asList("lunch", "dinner", "mexican"))
            .addComponent(rice, 1.0)
            .addComponent(beans, 0.5)
            .addComponent(chicken, 0.75)
            .build();
            
        assertEquals(burritoBowl.hashCode(), burritoBowl2.hashCode(), 
            "Hash codes should be equal for equal objects");
    }
}
