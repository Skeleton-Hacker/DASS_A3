use diet_manager::food::{BasicFood, CompositeFood, Food, FoodProvider};
use std::collections::HashMap;

// Mock implementation of FoodProvider for testing
struct MockFoodProvider {
    basic_foods: HashMap<String, BasicFood>,
    composite_foods: HashMap<String, CompositeFood>,
}

impl MockFoodProvider {
    fn new() -> Self {
        let mut basic_foods = HashMap::new();
        basic_foods.insert(
            "Bread".to_string(),
            BasicFood::new("Bread", vec!["bakery".to_string()], 80.0),
        );
        basic_foods.insert(
            "Peanut Butter".to_string(),
            BasicFood::new("Peanut Butter", vec!["spread".to_string(), "protein".to_string()], 190.0),
        );
        basic_foods.insert(
            "Jelly".to_string(),
            BasicFood::new("Jelly", vec!["spread".to_string(), "sweet".to_string()], 50.0),
        );
        
        let mut composite_foods = HashMap::new();
        let mut pb_sandwich = CompositeFood::new("PB Sandwich", vec!["sandwich".to_string()]);
        pb_sandwich.add_ingredient("Bread", 2.0, false);
        pb_sandwich.add_ingredient("Peanut Butter", 1.0, false);
        pb_sandwich.set_nutrition(350.0);
        
        composite_foods.insert("PB Sandwich".to_string(), pb_sandwich);
        
        Self {
            basic_foods,
            composite_foods,
        }
    }
}

impl FoodProvider for MockFoodProvider {
    fn get_basic_food(&self, name: &str) -> Option<&dyn Food> {
        self.basic_foods.get(name).map(|f| f as &dyn Food)
    }
    
    fn get_composite_food(&self, name: &str) -> Option<&dyn Food> {
        self.composite_foods.get(name).map(|f| f as &dyn Food)
    }
}

#[test]
fn test_composite_food_creation() {
    let composite = CompositeFood::new(
        "PB&J Sandwich", 
        vec!["sandwich".to_string(), "lunch".to_string()],
    );
    
    assert_eq!(composite.name(), "PB&J Sandwich");
    assert_eq!(composite.calories_per_serving(), 0.0); // Initially 0 calories
    assert_eq!(composite.keywords().len(), 2);
    assert!(composite.is_composite());
    assert!(composite.ingredients().is_empty());
}

#[test]
fn test_adding_ingredients() {
    let mut composite = CompositeFood::new("PB&J Sandwich", vec!["sandwich".to_string()]);
    
    composite.add_ingredient("Bread", 2.0, false);
    composite.add_ingredient("Peanut Butter", 1.0, false);
    composite.add_ingredient("Jelly", 1.0, false);
    
    assert_eq!(composite.ingredients().len(), 3);
    assert_eq!(composite.ingredients()[0].food_name, "Bread");
    assert_eq!(composite.ingredients()[0].servings, 2.0);
    assert_eq!(composite.ingredients()[0].is_composite, false);
}

#[test]
fn test_calculate_nutrition() {
    let provider = MockFoodProvider::new();
    let mut composite = CompositeFood::new("PB&J Sandwich", vec!["sandwich".to_string()]);
    
    composite.add_ingredient("Bread", 2.0, false);
    composite.add_ingredient("Peanut Butter", 1.0, false);
    composite.add_ingredient("Jelly", 1.0, false);
    
    // Calculate nutrition
    let result = composite.calculate_nutrition(&provider);
    assert!(result.is_ok());
    
    // Expected: (2 * 80.0) + 190.0 + 50.0 = 400.0
    assert_eq!(composite.calories_per_serving(), 400.0);
}

#[test]
fn test_nested_composite_foods() {
    let provider = MockFoodProvider::new();
    let mut pbj_deluxe = CompositeFood::new("PB&J Deluxe", vec!["sandwich".to_string(), "fancy".to_string()]);
    
    // Add a regular food
    pbj_deluxe.add_ingredient("Jelly", 2.0, false);
    
    // Add a composite food (PB Sandwich)
    pbj_deluxe.add_ingredient("PB Sandwich", 1.0, true);
    
    // Calculate nutrition
    let result = pbj_deluxe.calculate_nutrition(&provider);
    assert!(result.is_ok());
    
    // Expected: (2 * 50.0) + 350.0 = 450.0
    assert_eq!(pbj_deluxe.calories_per_serving(), 450.0);
}

#[test]
fn test_ingredient_not_found() {
    let provider = MockFoodProvider::new();
    let mut composite = CompositeFood::new("Bad Sandwich", vec!["sandwich".to_string()]);
    
    composite.add_ingredient("NonExistentFood", 1.0, false);
    
    let result = composite.calculate_nutrition(&provider);
    assert!(result.is_err());
    assert_eq!(result.unwrap_err(), "Ingredient not found: NonExistentFood");
}