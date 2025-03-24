use diet_manager::database::FoodDatabase;
use diet_manager::food::{BasicFood, CompositeFood, Food}; // Add Food trait here
use std::fs;
use std::path::Path;

const TEST_BASIC_FOODS_PATH: &str = "tests/data/integration_basic_foods.csv";
const TEST_COMPOSITE_FOODS_PATH: &str = "tests/data/integration_composite_foods.csv";

// Helper function to ensure test directory exists
fn setup_test_dirs() {
    let dir = Path::new("tests/data");
    if !dir.exists() {
        fs::create_dir_all(dir).unwrap();
    }
}

// Helper function to clean up test files
fn cleanup_test_files() {
    let basic_path = Path::new(TEST_BASIC_FOODS_PATH);
    let composite_path = Path::new(TEST_COMPOSITE_FOODS_PATH);
    
    if basic_path.exists() {
        fs::remove_file(basic_path).unwrap();
    }
    
    if composite_path.exists() {
        fs::remove_file(composite_path).unwrap();
    }
}

// Test a complete user flow: create foods, combine them, save, load, search
#[test]
fn test_complete_user_flow() {
    setup_test_dirs();
    cleanup_test_files();
    
    // 1. Create a new database
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // 2. Add basic foods
    let bread = BasicFood::new(
        "Whole Wheat Bread", 
        vec!["grain".to_string(), "bakery".to_string(), "sandwich".to_string()],
        80.0
    );
    let turkey = BasicFood::new(
        "Turkey Slices", 
        vec!["meat".to_string(), "protein".to_string(), "sandwich".to_string(), "deli".to_string()],
        22.0
    );
    let cheese = BasicFood::new(
        "Swiss Cheese", 
        vec!["dairy".to_string(), "protein".to_string(), "sandwich".to_string()],
        106.0
    );
    let lettuce = BasicFood::new(
        "Lettuce", 
        vec!["vegetable".to_string(), "green".to_string(), "sandwich".to_string()],
        5.0
    );
    let tomato = BasicFood::new(
        "Tomato Slice", 
        vec!["vegetable".to_string(), "red".to_string(), "sandwich".to_string()],
        3.0
    );
    let mayo = BasicFood::new(
        "Mayonnaise", 
        vec!["condiment".to_string(), "fat".to_string(), "spread".to_string(), "sandwich".to_string()],
        94.0
    );
    
    db.add_basic_food(bread);
    db.add_basic_food(turkey);
    db.add_basic_food(cheese);
    db.add_basic_food(lettuce);
    db.add_basic_food(tomato);
    db.add_basic_food(mayo);
    
    // 3. Create a composite food (turkey and cheese sandwich)
    let mut turkey_sandwich = CompositeFood::new(
        "Turkey and Cheese Sandwich", 
        vec!["sandwich".to_string(), "lunch".to_string(), "protein".to_string()]
    );
    
    turkey_sandwich.add_ingredient("Whole Wheat Bread", 2.0, false);
    turkey_sandwich.add_ingredient("Turkey Slices", 4.0, false);
    turkey_sandwich.add_ingredient("Swiss Cheese", 1.0, false);
    turkey_sandwich.add_ingredient("Lettuce", 2.0, false);
    turkey_sandwich.add_ingredient("Tomato Slice", 2.0, false);
    turkey_sandwich.add_ingredient("Mayonnaise", 1.0, false);
    
    // 4. Calculate nutrition
    turkey_sandwich.calculate_nutrition(&db).unwrap();
    
    // 5. Add to database
    db.add_composite_food(turkey_sandwich);
    
    // 6. Search for sandwich-related foods
    let (basic_results, composite_results) = db.search_foods("sandwich");
    
    // All foods should match since all have "sandwich" as a keyword
    assert_eq!(basic_results.len(), 6);
    assert_eq!(composite_results.len(), 1);
    
    // 7. Search for protein-related foods
    let (basic_results, composite_results) = db.search_foods("protein");
    assert_eq!(basic_results.len(), 2); // Turkey and Cheese
    assert_eq!(composite_results.len(), 1); // The sandwich
    
    // 8. Save the database
    db.save().unwrap();
    
    // 9. Create a new database instance and load data
    let mut new_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    new_db.load().unwrap();
    
    // 10. Check that everything loaded correctly
    assert_eq!(new_db.list_basic_foods().len(), 6);
    assert_eq!(new_db.list_composite_foods().len(), 1);
    
    // 11. Get and check the composite food
    let loaded_sandwich = new_db.get_composite_food("Turkey and Cheese Sandwich").unwrap();
    
    // Expected: (2*80) + (4*22) + 106 + (2*5) + (2*3) + 94 = 160 + 88 + 106 + 10 + 6 + 94 = 464
    assert_eq!(loaded_sandwich.calories_per_serving(), 464.0);
    
    // 12. Create a new composite food using the loaded sandwich
    let mut double_decker = CompositeFood::new(
        "Double Decker Sandwich", 
        vec!["big".to_string(), "meal".to_string(), "sandwich".to_string()]
    );
    
    double_decker.add_ingredient("Turkey and Cheese Sandwich", 2.0, true);
    double_decker.add_ingredient("Lettuce", 1.0, false);
    double_decker.calculate_nutrition(&new_db).unwrap();
    
    // Expected: (2*464) + 5 = 933
    assert_eq!(double_decker.calories_per_serving(), 933.0);
    
    new_db.add_composite_food(double_decker);
    
    // 13. Save the updated database
    new_db.save().unwrap();
    
    // 14. Load again and verify
    let mut final_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    final_db.load().unwrap();
    
    let loaded_double_decker = final_db.get_composite_food("Double Decker Sandwich").unwrap();
    assert_eq!(loaded_double_decker.calories_per_serving(), 933.0);
    
    cleanup_test_files();
}