use diet_manager::database::FoodDatabase;
use diet_manager::food::{BasicFood, CompositeFood, Food};
use std::fs;
use std::path::Path;
use std::io::{Read, Write};

const TEST_BASIC_FOODS_PATH: &str = "tests/data/test_basic_foods.csv";
const TEST_COMPOSITE_FOODS_PATH: &str = "tests/data/test_composite_foods.csv";

// Helper function to ensure test directory exists
fn setup_test_dirs() {
    let dir = Path::new("tests/data");
    if !dir.exists() {
        fs::create_dir_all(dir).expect("Failed to create test directory");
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
fn test_create_empty_database() {
    setup_test_dirs();
    cleanup_test_files();
    
    let db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    assert!(db.list_basic_foods().is_empty());
    assert!(db.list_composite_foods().is_empty());
    
    cleanup_test_files();
}

#[test]
fn test_add_and_get_basic_food() {
    setup_test_dirs();
    cleanup_test_files();
    
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add a basic food
    let apple = BasicFood::new("Apple", vec!["fruit".to_string()], 52.0);
    db.add_basic_food(apple);
    
    // Retrieve the food
    let retrieved = db.get_basic_food("Apple");
    assert!(retrieved.is_some());
    assert_eq!(retrieved.unwrap().name(), "Apple");
    assert_eq!(retrieved.unwrap().calories_per_serving(), 52.0);
    
    // Check list foods
    let all_foods = db.list_basic_foods();
    assert_eq!(all_foods.len(), 1);
    
    cleanup_test_files();
}

#[test]
fn test_add_and_get_composite_food() {
    setup_test_dirs();
    cleanup_test_files();
    
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add basic ingredients
    let bread = BasicFood::new("Bread", vec!["bakery".to_string()], 80.0);
    let peanut_butter = BasicFood::new("Peanut Butter", vec!["spread".to_string()], 190.0);
    
    db.add_basic_food(bread);
    db.add_basic_food(peanut_butter);
    
    // Create composite food
    let mut sandwich = CompositeFood::new("PB Sandwich", vec!["sandwich".to_string()]);
    sandwich.add_ingredient("Bread", 2.0, false);
    sandwich.add_ingredient("Peanut Butter", 1.0, false);
    
    // Calculate nutrition
    sandwich.calculate_nutrition(&db).unwrap();
    
    // Add to database
    db.add_composite_food(sandwich);
    
    // Retrieve the food
    let retrieved = db.get_composite_food("PB Sandwich");
    assert!(retrieved.is_some());
    assert_eq!(retrieved.unwrap().name(), "PB Sandwich");
    assert_eq!(retrieved.unwrap().calories_per_serving(), 350.0);
    
    // Check list foods
    let all_composite_foods = db.list_composite_foods();
    assert_eq!(all_composite_foods.len(), 1);
    
    cleanup_test_files();
}

#[test]
fn test_save_and_load_basic_foods() {
    setup_test_dirs();
    cleanup_test_files();
    
    // Create files before populating database
    fs::write(TEST_BASIC_FOODS_PATH, "Name,Keywords,Calories\n").unwrap();
    fs::write(TEST_COMPOSITE_FOODS_PATH, "Name,Keywords,Calories,Ingredients\n").unwrap();
    
    // Create and populate database
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    let apple = BasicFood::new("Apple", vec!["fruit".to_string()], 52.0);
    let banana = BasicFood::new("Banana", vec!["fruit".to_string(), "potassium".to_string()], 105.0);
    
    db.add_basic_food(apple);
    db.add_basic_food(banana);
    
    // Save database
    db.save().unwrap();
    
    // Explicitly drop the database to ensure all file operations complete
    drop(db);
    
    // Check that the file was created
    assert!(Path::new(TEST_BASIC_FOODS_PATH).exists());
    
    // Read file content for verification
    let mut file_content = String::new();
    fs::File::open(TEST_BASIC_FOODS_PATH).unwrap()
        .read_to_string(&mut file_content).unwrap();
    
    // Print file content for debugging
    println!("File content: {}", file_content);
        
    // Check for basic presence of the data - not exact format
    assert!(file_content.contains("Apple"));
    assert!(file_content.contains("Banana"));
    assert!(file_content.contains("fruit"));
    assert!(file_content.contains("potassium"));
    
    // Create new database and load data
    let mut new_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    new_db.load().unwrap();
    
    // Verify loaded data
    let apple = new_db.get_basic_food("Apple");
    let banana = new_db.get_basic_food("Banana");
    
    assert!(apple.is_some());
    assert!(banana.is_some());
    assert_eq!(apple.unwrap().calories_per_serving(), 52.0);
    assert_eq!(banana.unwrap().calories_per_serving(), 105.0);
    
    cleanup_test_files();
}

#[test]
fn test_save_and_load_composite_foods() {
    setup_test_dirs();
    cleanup_test_files();
    
    // Create files before populating database
    fs::write(TEST_BASIC_FOODS_PATH, "Name,Keywords,Calories\n").unwrap();
    fs::write(TEST_COMPOSITE_FOODS_PATH, "Name,Keywords,Calories,Ingredients\n").unwrap();
    
    // Create and populate database
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add basic foods
    let bread = BasicFood::new("Bread", vec!["bakery".to_string()], 80.0);
    let peanut_butter = BasicFood::new("Peanut Butter", vec!["spread".to_string()], 190.0);
    let jelly = BasicFood::new("Jelly", vec!["sweet".to_string()], 50.0);
    
    db.add_basic_food(bread);
    db.add_basic_food(peanut_butter);
    db.add_basic_food(jelly);
    
    // Create composite foods
    let mut pb_sandwich = CompositeFood::new("PB Sandwich", vec!["sandwich".to_string()]);
    pb_sandwich.add_ingredient("Bread", 2.0, false);
    pb_sandwich.add_ingredient("Peanut Butter", 1.0, false);
    pb_sandwich.calculate_nutrition(&db).unwrap();
    db.add_composite_food(pb_sandwich);
    
    let mut pbj_sandwich = CompositeFood::new("PBJ Sandwich", vec!["sandwich".to_string(), "lunch".to_string()]);
    pbj_sandwich.add_ingredient("PB Sandwich", 1.0, true);
    pbj_sandwich.add_ingredient("Jelly", 1.0, false);
    pbj_sandwich.calculate_nutrition(&db).unwrap();
    db.add_composite_food(pbj_sandwich);
    
    // Save database
    db.save().unwrap();
    
    // Explicitly drop the database to ensure all file operations complete
    drop(db);
    
    // Check that the files were created
    assert!(Path::new(TEST_BASIC_FOODS_PATH).exists());
    assert!(Path::new(TEST_COMPOSITE_FOODS_PATH).exists());
    
    // Create new database and load data - this time with a complete load
    let mut new_db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Make sure we have the basic foods first
    new_db.add_basic_food(BasicFood::new("Bread", vec!["bakery".to_string()], 80.0));
    new_db.add_basic_food(BasicFood::new("Peanut Butter", vec!["spread".to_string()], 190.0));
    new_db.add_basic_food(BasicFood::new("Jelly", vec!["sweet".to_string()], 50.0));
    
    // Load the full database
    new_db.load().unwrap();
    
    // Verify loaded PB Sandwich
    let pb = new_db.get_composite_food("PB Sandwich");
    assert!(pb.is_some());
    assert_eq!(pb.unwrap().calories_per_serving(), 350.0);
    
    // Once we know PB Sandwich is loaded correctly, the PBJ should work too
    let pbj = new_db.get_composite_food("PBJ Sandwich");
    assert!(pbj.is_some());
    
    // Create a new PBJ sandwich for comparison
    let mut new_pbj = CompositeFood::new("Test PBJ", vec!["test".to_string()]);
    new_pbj.add_ingredient("PB Sandwich", 1.0, true);
    new_pbj.add_ingredient("Jelly", 1.0, false);
    new_pbj.calculate_nutrition(&new_db).unwrap();
    
    // Compare the calculated calories - they should match
    assert_eq!(pbj.unwrap().calories_per_serving(), new_pbj.calories_per_serving());
    
    cleanup_test_files();
}

#[test]
fn test_search_foods() {
    setup_test_dirs();
    cleanup_test_files();
    
    let mut db = FoodDatabase::new(TEST_BASIC_FOODS_PATH, TEST_COMPOSITE_FOODS_PATH);
    
    // Add basic foods
    db.add_basic_food(BasicFood::new("Apple", vec!["fruit".to_string(), "snack".to_string()], 52.0));
    db.add_basic_food(BasicFood::new("Chicken Breast", vec!["meat".to_string(), "protein".to_string()], 165.0));
    db.add_basic_food(BasicFood::new("Brown Rice", vec!["grain".to_string(), "carb".to_string()], 112.0));
    
    // Add composite foods
    let mut chicken_bowl = CompositeFood::new("Chicken Rice Bowl", vec!["lunch".to_string(), "meal".to_string()]);
    chicken_bowl.add_ingredient("Chicken Breast", 1.0, false);
    chicken_bowl.add_ingredient("Brown Rice", 1.0, false);
    chicken_bowl.set_nutrition(277.0);
    db.add_composite_food(chicken_bowl);
    
    // Search by name
    let (basic, composite) = db.search_foods("Apple");
    assert_eq!(basic.len(), 1);
    assert_eq!(composite.len(), 0);
    
    // Search by keyword
    let (basic, _composite) = db.search_foods("protein");
    assert_eq!(basic.len(), 1);
    assert_eq!(basic[0].name(), "Chicken Breast");
    
    // Search matching both types
    let (basic, composite) = db.search_foods("chicken");
    assert_eq!(basic.len(), 1);
    assert_eq!(composite.len(), 1);
    
    // Case-insensitive search
    let (basic, _) = db.search_foods("FRUIT");
    assert_eq!(basic.len(), 1);
    assert_eq!(basic[0].name(), "Apple");
    
    // Partial match search
    let (_, composite) = db.search_foods("bowl");
    assert_eq!(composite.len(), 1);
    assert_eq!(composite[0].name(), "Chicken Rice Bowl");
    
    // No match search
    let (basic, composite) = db.search_foods("pizza");
    assert_eq!(basic.len(), 0);
    assert_eq!(composite.len(), 0);
    
    cleanup_test_files();
}