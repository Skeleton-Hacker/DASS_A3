use diet_manager::food::{BasicFood, Food};

#[test]
fn test_basic_food_creation() {
    let food = BasicFood::new(
        "Apple", 
        vec!["fruit".to_string(), "healthy".to_string(), "snack".to_string()],
        52.0,
    );
    
    assert_eq!(food.name(), "Apple");
    assert_eq!(food.calories_per_serving(), 52.0);
    assert_eq!(food.keywords().len(), 3);
    assert_eq!(food.keywords()[0], "fruit");
    assert!(!food.is_composite());
}

#[test]
fn test_basic_food_calories_for_servings() {
    let food = BasicFood::new("Bread", vec!["bakery".to_string()], 100.0);
    
    assert_eq!(food.calories_for_servings(1.0), 100.0);
    assert_eq!(food.calories_for_servings(2.5), 250.0);
    assert_eq!(food.calories_for_servings(0.0), 0.0);
}

#[test]
fn test_basic_food_search_matches() {
    let food = BasicFood::new(
        "Cheddar Cheese", 
        vec!["dairy".to_string(), "protein".to_string()],
        113.0,
    );
    
    // Test exact matches
    assert!(food.matches_search("Cheddar"));
    assert!(food.matches_search("cheese"));
    assert!(food.matches_search("dairy"));
    
    // Test case insensitivity
    assert!(food.matches_search("CHEDDAR"));
    assert!(food.matches_search("Dairy"));
    
    // Test partial matches
    assert!(food.matches_search("ched"));
    assert!(food.matches_search("pro"));
    
    // Test non-matches
    assert!(!food.matches_search("meat"));
    assert!(!food.matches_search("vegetable"));
}