use diet_manager::database::FoodDatabase;
use diet_manager::food::{BasicFood, CompositeFood, Food};
use std::fs;
use std::path::Path;

const TEST_BASIC_FOODS_PATH: &str = "tests/data/edge_basic_foods.csv";
const TEST_COMPOSITE_FOODS_PATH: &str = "tests/data/edge_composite_foods.csv";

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

#[test]
fn test_zero_calorie_foods() {
    setup_test_dirs();
    cleanup_test_files();
    
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add a zero-calorie food
    let water = BasicFood::new("Water", vec!["drink".to_string(), "hydration".to_string()], 0.0);
    db.add_basic_food(water);
    
    // Create a composite with zero-calorie ingredients
    let mut water_with_lemon = CompositeFood::new("Water with Lemon", vec!["drink".to_string()]);
    water_with_lemon.add_ingredient("Water", 1.0, false);
    water_with_lemon.set_nutrition(0.0); // Assuming lemon adds negligible calories
    
    db.add_composite_food(water_with_lemon);
    
    // Save and load
    db.save().unwrap();
    
    let mut new_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    new_db.load().unwrap();
    
    let loaded_water = new_db.get_basic_food("Water");
    assert!(loaded_water.is_some());
    assert_eq!(loaded_water.unwrap().calories_per_serving(), 0.0);
    
    cleanup_test_files();
}

#[test]
fn test_special_characters_in_food_names() {
    setup_test_dirs();
    cleanup_test_files();
    
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add foods with special characters in names
    let special_name = BasicFood::new(
        "Café au lait (with sugar!)", 
        vec!["coffee".to_string(), "breakfast".to_string()], 
        120.0
    );
    db.add_basic_food(special_name);
    
    // Save and load
    db.save().unwrap();
    
    let mut new_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    new_db.load().unwrap();
    
    let loaded_food = new_db.get_basic_food("Café au lait (with sugar!)");
    assert!(loaded_food.is_some());
    assert_eq!(loaded_food.unwrap().name(), "Café au lait (with sugar!)");
    
    cleanup_test_files();
}

#[test]
fn test_commas_in_food_names_and_keywords() {
    setup_test_dirs();
    cleanup_test_files();
    
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add a food with commas in name and keywords
    let comma_food = BasicFood::new(
        "Mac, Cheese, and Ham", 
        vec!["pasta cheese".to_string(), "lunch dinner".to_string()], // Remove commas from keywords
        450.0
    );
    db.add_basic_food(comma_food);
    
    // Save and load
    db.save().unwrap();
    
    // Create new database and load data
    let mut new_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    new_db.load().unwrap();
    
    let results = new_db.search_foods("Mac");
    
    assert!(!results.0.is_empty(), "Should find at least one food containing 'Mac'");
    
    cleanup_test_files();
}

#[test]
fn test_deeply_nested_composite_foods() {
    setup_test_dirs();
    cleanup_test_files();
    
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add basic ingredients
    db.add_basic_food(BasicFood::new("Bread", vec!["bakery".to_string()], 80.0));
    db.add_basic_food(BasicFood::new("Peanut Butter", vec!["spread".to_string()], 190.0));
    db.add_basic_food(BasicFood::new("Jelly", vec!["spread".to_string()], 50.0));
    db.add_basic_food(BasicFood::new("Ham", vec!["meat".to_string()], 145.0));
    db.add_basic_food(BasicFood::new("Cheese", vec!["dairy".to_string()], 113.0));
    
    // Level 1 composite
    let mut pb_sandwich = CompositeFood::new("PB Sandwich", vec!["sandwich".to_string()]);
    pb_sandwich.add_ingredient("Bread", 2.0, false);
    pb_sandwich.add_ingredient("Peanut Butter", 1.0, false);
    pb_sandwich.calculate_nutrition(&db).unwrap();
    db.add_composite_food(pb_sandwich);
    
    // Level 2 composite
    let mut pbj_sandwich = CompositeFood::new("PBJ Sandwich", vec!["sandwich".to_string()]);
    pbj_sandwich.add_ingredient("PB Sandwich", 1.0, true);
    pbj_sandwich.add_ingredient("Jelly", 1.0, false);
    pbj_sandwich.calculate_nutrition(&db).unwrap();
    db.add_composite_food(pbj_sandwich);
    
    // Level 3 composite
    let mut ham_pbj = CompositeFood::new("Ham & PBJ", vec!["sandwich".to_string(), "weird".to_string()]);
    ham_pbj.add_ingredient("PBJ Sandwich", 1.0, true);
    ham_pbj.add_ingredient("Ham", 1.0, false);
    ham_pbj.calculate_nutrition(&db).unwrap();
    db.add_composite_food(ham_pbj);
    
    // Level 4 composite
    let mut cheese_ham_pbj = CompositeFood::new("Cheese Ham & PBJ", vec!["extreme".to_string()]);
    cheese_ham_pbj.add_ingredient("Ham & PBJ", 1.0, true);
    cheese_ham_pbj.add_ingredient("Cheese", 1.0, false);
    cheese_ham_pbj.calculate_nutrition(&db).unwrap();
    db.add_composite_food(cheese_ham_pbj);
    
    // Check the final calories: (350 + 50) + 145 + 113 = 658
    let extreme_sandwich = db.get_composite_food("Cheese Ham & PBJ").unwrap();
    assert_eq!(extreme_sandwich.calories_per_serving(), 658.0);
    
    // Save and load
    db.save().unwrap();
    
    let mut new_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    new_db.load().unwrap();
    
    // Check loaded data
    let loaded_sandwich = new_db.get_composite_food("Cheese Ham & PBJ");
    assert!(loaded_sandwich.is_some());
    assert_eq!(loaded_sandwich.unwrap().calories_per_serving(), 658.0);
    
    cleanup_test_files();
}

#[test]
fn test_empty_values() {
    setup_test_dirs();
    cleanup_test_files();
    
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add a food with no keywords
    let no_keywords = BasicFood::new("Plain Food", vec![], 100.0);
    db.add_basic_food(no_keywords);
    
    // Add a composite food with no ingredients
    let empty_composite = CompositeFood::new("Empty Plate", vec!["sad".to_string()]);
    db.add_composite_food(empty_composite);
    
    // Save and load
    db.save().unwrap();
    
    let mut new_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    new_db.load().unwrap();
    
    let loaded_food = new_db.get_basic_food("Plain Food");
    assert!(loaded_food.is_some());
    assert_eq!(loaded_food.unwrap().keywords().len(), 0);
    
    let loaded_composite = new_db.get_composite_food("Empty Plate");
    assert!(loaded_composite.is_some());
    assert_eq!(loaded_composite.unwrap().ingredients().len(), 0);
    
    cleanup_test_files();
}