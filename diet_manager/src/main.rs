mod food;
mod database;

use std::io::{self, Write};
use database::FoodDatabase;
use food::{BasicFood, CompositeFood, Food};

// File paths for database
const BASIC_FOODS_PATH: &str = "data/single_foods.csv";
const COMPOSITE_FOODS_PATH: &str = "data/composite_foods.csv";

fn main() {
    // Create database
    let mut database = FoodDatabase::new(BASIC_FOODS_PATH, COMPOSITE_FOODS_PATH);
    
    // Load existing data
    match database.load() {
        Ok(_) => println!("Database loaded successfully."),
        Err(e) => println!("Error loading database: {}. Starting with empty database.", e),
    }
    
    println!("Welcome to Diet Manager!");
    
    // Main program loop
    loop {
        println!("\n===== Diet Manager Menu =====");
        println!("1. Add a basic food");
        println!("2. Create a composite food");
        println!("3. List all basic foods");
        println!("4. List all composite foods");
        println!("5. Search foods");
        println!("6. View food details");
        println!("7. Save database");
        println!("8. Exit");
        
        print!("Enter your choice: ");
        io::stdout().flush().unwrap();
        
        let mut input = String::new();
        io::stdin().read_line(&mut input).expect("Failed to read input");
        
        match input.trim() {
            "1" => add_basic_food(&mut database),
            "2" => create_composite_food(&mut database),
            "3" => list_basic_foods(&database),
            "4" => list_composite_foods(&database),
            "5" => search_foods(&database),
            "6" => view_food_details(&database),
            "7" => {
                match database.save() {
                    Ok(_) => println!("Database saved successfully."),
                    Err(e) => println!("Error saving database: {}", e),
                }
            },
            "8" => {
                // Save database before exiting
                match database.save() {
                    Ok(_) => println!("Database saved successfully."),
                    Err(e) => println!("Error saving database: {}", e),
                }
                println!("Thank you for using Diet Manager!");
                break;
            },
            _ => println!("Invalid option. Please try again."),
        }
    }
}

/// Function to add a new basic food
fn add_basic_food(database: &mut FoodDatabase) {
    println!("\n----- Add Basic Food -----");
    
    // Get food name
    print!("Enter food name: ");
    io::stdout().flush().unwrap();
    let mut name = String::new();
    io::stdin().read_line(&mut name).unwrap();
    let name = name.trim();
    
    if name.is_empty() {
        println!("Food name cannot be empty. Operation cancelled.");
        return;
    }
    
    // Get keywords
    print!("Enter search keywords (comma-separated): ");
    io::stdout().flush().unwrap();
    let mut keywords_input = String::new();
    io::stdin().read_line(&mut keywords_input).unwrap();
    
    let keywords: Vec<String> = keywords_input
        .trim()
        .split(',')
        .map(|k| k.trim().to_string())
        .filter(|k| !k.is_empty())
        .collect();
    
    // Get calories
    print!("Enter calories per serving: ");
    io::stdout().flush().unwrap();
    let mut calories_input = String::new();
    io::stdin().read_line(&mut calories_input).unwrap();
    
    let calories = match calories_input.trim().parse::<f32>() {
        Ok(val) if val >= 0.0 => val,
        _ => {
            println!("Invalid calorie value. Operation cancelled.");
            return;
        }
    };
    
    // Create and add the food
    let food = BasicFood::new(name, keywords, calories);
    database.add_basic_food(food);
    
    println!("Basic food added successfully!");
}

/// Function to create a new composite food
fn create_composite_food(database: &mut FoodDatabase) {
    println!("\n----- Create Composite Food -----");
    
    // Get food name
    print!("Enter composite food name: ");
    io::stdout().flush().unwrap();
    let mut name = String::new();
    io::stdin().read_line(&mut name).unwrap();
    let name = name.trim();
    
    if name.is_empty() {
        println!("Food name cannot be empty. Operation cancelled.");
        return;
    }
    
    // Get keywords
    print!("Enter search keywords (comma-separated): ");
    io::stdout().flush().unwrap();
    let mut keywords_input = String::new();
    io::stdin().read_line(&mut keywords_input).unwrap();
    
    let keywords: Vec<String> = keywords_input
        .trim()
        .split(',')
        .map(|k| k.trim().to_string())
        .filter(|k| !k.is_empty())
        .collect();
    
    // Create composite food
    let mut composite_food = CompositeFood::new(name, keywords);
    
    // Add ingredients
    println!("Adding ingredients (enter an empty food name to finish):");
    loop {
        println!("\nAvailable foods:");
        println!("Basic foods:");
        for (i, food) in database.list_basic_foods().iter().enumerate() {
            println!("  {}. {} ({} calories/serving)", i + 1, food.name(), food.calories_per_serving());
        }
        
        println!("Composite foods:");
        for (i, food) in database.list_composite_foods().iter().enumerate() {
            println!("  {}. {} ({} calories/serving)", 
                i + 1 + database.list_basic_foods().len(), 
                food.name(), 
                food.calories_per_serving()
            );
        }
        
        // Get ingredient name
        print!("\nEnter ingredient name (or empty to finish): ");
        io::stdout().flush().unwrap();
        let mut ingredient_name = String::new();
        io::stdin().read_line(&mut ingredient_name).unwrap();
        let ingredient_name = ingredient_name.trim();
        
        if ingredient_name.is_empty() {
            break;
        }
        
        // Check if the ingredient exists
        let is_basic = database.get_basic_food(ingredient_name).is_some();
        let is_composite = database.get_composite_food(ingredient_name).is_some();
        
        if !is_basic && !is_composite {
            println!("Food '{}' not found. Please try again.", ingredient_name);
            continue;
        }
        
        // Get servings
        print!("Enter number of servings: ");
        io::stdout().flush().unwrap();
        let mut servings_input = String::new();
        io::stdin().read_line(&mut servings_input).unwrap();
        
        let servings = match servings_input.trim().parse::<f32>() {
            Ok(val) if val > 0.0 => val,
            _ => {
                println!("Invalid serving value. Please try again.");
                continue;
            }
        };
        
        // Add ingredient to composite food
        composite_food.add_ingredient(ingredient_name, servings, is_composite);
        println!("Ingredient added successfully!");
    }
    
    // Calculate nutrition values
    if let Err(e) = composite_food.calculate_nutrition(&*database) {
        println!("Error calculating nutrition: {}. Operation cancelled.", e);
        return;
    }
    
    // Add composite food to database
    database.add_composite_food(composite_food);
    println!("Composite food created successfully!");
}

/// Function to list all basic foods
fn list_basic_foods(database: &FoodDatabase) {
    println!("\n----- Basic Foods -----");
    
    let foods = database.list_basic_foods();
    
    if foods.is_empty() {
        println!("No basic foods in database.");
        return;
    }
    
    for (i, food) in foods.iter().enumerate() {
        println!("{}. {} - {:.1} calories/serving", 
            i + 1, 
            food.name(), 
            food.calories_per_serving()
        );
    }
}

/// Function to list all composite foods
fn list_composite_foods(database: &FoodDatabase) {
    println!("\n----- Composite Foods -----");
    
    let foods = database.list_composite_foods();
    
    if foods.is_empty() {
        println!("No composite foods in database.");
        return;
    }
    
    for (i, food) in foods.iter().enumerate() {
        println!("{}. {} - {:.1} calories/serving", 
            i + 1, 
            food.name(), 
            food.calories_per_serving()
        );
    }
}

/// Function to search foods by keyword
fn search_foods(database: &FoodDatabase) {
    println!("\n----- Search Foods -----");
    
    print!("Enter search term: ");
    io::stdout().flush().unwrap();
    let mut search_term = String::new();
    io::stdin().read_line(&mut search_term).unwrap();
    let search_term = search_term.trim();
    
    if search_term.is_empty() {
        println!("Search term cannot be empty.");
        return;
    }
    
    let (basic_results, composite_results) = database.search_foods(search_term);
    
    println!("Search results for '{}':", search_term);
    
    if basic_results.is_empty() && composite_results.is_empty() {
        println!("No results found.");
        return;
    }
    
    if !basic_results.is_empty() {
        println!("Basic foods:");
        for (i, food) in basic_results.iter().enumerate() {
            println!("  {}. {} - {:.1} calories/serving", 
                i + 1, 
                food.name(), 
                food.calories_per_serving()
            );
        }
    }
    
    if !composite_results.is_empty() {
        println!("Composite foods:");
        for (i, food) in composite_results.iter().enumerate() {
            println!("  {}. {} - {:.1} calories/serving", 
                i + 1 + basic_results.len(), 
                food.name(), 
                food.calories_per_serving()
            );
        }
    }
}

/// Function to view detailed information about a food
fn view_food_details(database: &FoodDatabase) {
    println!("\n----- View Food Details -----");
    
    print!("Enter food name: ");
    io::stdout().flush().unwrap();
    let mut name = String::new();
    io::stdin().read_line(&mut name).unwrap();
    let name = name.trim();
    
    if name.is_empty() {
        println!("Food name cannot be empty.");
        return;
    }
    
    // Check basic foods
    if let Some(food) = database.get_basic_food(name) {
        println!("Basic Food: {}", food.name());
        println!("Calories per serving: {:.1}", food.calories_per_serving());
        println!("Keywords: {}", food.keywords().join(", "));
        return;
    }
    
    // Check composite foods
    if let Some(food) = database.get_composite_food(name) {
        println!("Composite Food: {}", food.name());
        println!("Calories per serving: {:.1}", food.calories_per_serving());
        println!("Keywords: {}", food.keywords().join(", "));
        
        println!("Ingredients:");
        for ingredient in food.ingredients() {
            println!("  - {} ({} servings)", ingredient.food_name, ingredient.servings);
        }
        return;
    }
    
    println!("Food '{}' not found in database.", name);
}
