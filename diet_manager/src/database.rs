use std::collections::HashMap;
use std::error::Error;
use std::fs::File;
use std::path::Path;
use std::io::{Read, Write};

use crate::food::{Food, BasicFood, CompositeFood, FoodProvider};

/// Database for managing food items
pub struct FoodDatabase {
    basic_foods: HashMap<String, BasicFood>,
    composite_foods: HashMap<String, CompositeFood>,
    basic_foods_path: String,
    composite_foods_path: String,
}

impl FoodDatabase {
    /// Creates a new food database with specified file paths
    pub fn new(basic_foods_path: &str, composite_foods_path: &str) -> Self {
        Self {
            basic_foods: HashMap::new(),
            composite_foods: HashMap::new(),
            basic_foods_path: basic_foods_path.to_string(),
            composite_foods_path: composite_foods_path.to_string(),
        }
    }

    /// Load both basic and composite foods from files
    pub fn load(&mut self) -> Result<(), Box<dyn Error>> {
        self.load_basic_foods()?;
        self.load_composite_foods()?;
        Ok(())
    }
    
    /// Save both basic and composite foods to files
    pub fn save(&self) -> Result<(), Box<dyn std::error::Error>> {
        // Ensure the directories exist
        if let Some(parent) = Path::new(&self.basic_foods_path).parent() {
            std::fs::create_dir_all(parent)?;
        }
        if let Some(parent) = Path::new(&self.composite_foods_path).parent() {
            std::fs::create_dir_all(parent)?;
        }

        self.save_basic_foods()?;
        self.save_composite_foods()?;
        Ok(())
    }

    /// Loads basic foods from CSV file
    fn load_basic_foods(&mut self) -> Result<(), Box<dyn Error>> {
        if !Path::new(&self.basic_foods_path).exists() {
            return Ok(());
        }

        let mut rdr = csv::ReaderBuilder::new()
            .has_headers(true)
            .flexible(true) // Allow varying number of columns
            .from_path(&self.basic_foods_path)?;

        for result in rdr.records() {
            let record = result?;
            if record.len() >= 3 {
                let name = record[0].to_string();
                
                // Handle empty keywords field specifically
                let keywords = if record[1].is_empty() {
                    Vec::new()
                } else {
                    record[1]
                        .split('|')
                        .map(|k| k.trim().to_string())
                        .collect::<Vec<String>>()
                };
                
                let calories = record[2].parse::<f32>()?;

                let food = BasicFood::new(&name, keywords, calories);
                self.basic_foods.insert(name, food);
            }
        }

        Ok(())
    }

    /// Loads composite foods from CSV file
    fn load_composite_foods(&mut self) -> Result<(), Box<dyn Error>> {
        // Check if file exists
        if !Path::new(&self.composite_foods_path).exists() {
            return Ok(());
        }
        
        let mut file = File::open(&self.composite_foods_path)?;
        let mut contents = String::new();
        file.read_to_string(&mut contents)?;
        
        let mut rdr = csv::ReaderBuilder::new()
            .has_headers(true)
            .from_reader(contents.as_bytes());
        
        for result in rdr.records() {
            let record = result?;
            if record.len() >= 4 {
                let name = record[0].trim().to_string();
                let keywords = record[1].split('|')
                    .map(|k| k.trim().to_string())
                    .filter(|s| !s.is_empty())
                    .collect::<Vec<String>>();
                let calories = record[2].trim().parse::<f32>()?;
                
                // Parse ingredients list in format "food1:servings:isComposite;food2:servings:isComposite;..."
                let ingredients_str = record[3].trim();
                let mut composite_food = CompositeFood::new(&name, keywords);
                
                if !ingredients_str.is_empty() {
                    for ingredient_data in ingredients_str.split(';') {
                        let parts: Vec<&str> = ingredient_data.split(':').collect();
                        if parts.len() >= 3 {
                            let food_name = parts[0].trim();
                            let servings = parts[1].trim().parse::<f32>().unwrap_or(1.0);
                            let is_composite = parts[2].trim().parse::<bool>().unwrap_or(false);
                            
                            composite_food.add_ingredient(food_name, servings, is_composite);
                        }
                    }
                }
                
                // Set pre-calculated nutrition
                composite_food.set_nutrition(calories);
                
                self.composite_foods.insert(name, composite_food);
            }
        }

        Ok(())
    }

    /// Saves basic foods to CSV file
    fn save_basic_foods(&self) -> Result<(), Box<dyn Error>> {
        // Create directory if needed
        if let Some(parent) = Path::new(&self.basic_foods_path).parent() {
            std::fs::create_dir_all(parent)?;
        }

        // Use a proper CSV writer
        let mut writer = csv::WriterBuilder::new()
            .has_headers(true)
            .from_path(&self.basic_foods_path)?;

        // Write header
        writer.write_record(&["Name", "Keywords", "Calories"])?;

        // Write each food record, handling empty keywords specially
        for food in self.basic_foods.values() {
            let keywords = if food.keywords().is_empty() {
                // Use empty string for empty keywords list
                ""
            } else {
                &food.keywords().join("|")
            };
            
            writer.write_record(&[
                food.name(),
                keywords,
                &food.calories_per_serving().to_string(),
            ])?;
        }

        writer.flush()?;
        Ok(())
    }

    /// Saves composite foods to CSV file
    fn save_composite_foods(&self) -> Result<(), Box<dyn Error>> {
        // Create directory if needed
        if let Some(parent) = Path::new(&self.composite_foods_path).parent() {
            std::fs::create_dir_all(parent)?;
        }
        
        // Use CSV writer with proper quoting
        let mut writer = csv::WriterBuilder::new()
            .has_headers(true)
            .from_path(&self.composite_foods_path)?;
        
        // Write header
        writer.write_record(&["Name", "Keywords", "Calories", "Ingredients"])?;
        
        // Sort composite foods by name to ensure dependencies come first
        let mut sorted_foods: Vec<&CompositeFood> = self.composite_foods.values().collect();
        sorted_foods.sort_by_key(|f| f.name());
        
        // Write food data
        for food in sorted_foods {
            let keywords = food.keywords().join("|");
            
            // Format ingredients
            let mut ingredients_parts = Vec::new();
            for ingredient in food.ingredients() {
                ingredients_parts.push(format!(
                    "{}:{}:{}",
                    ingredient.food_name,
                    ingredient.servings,
                    ingredient.is_composite
                ));
            }
            let ingredients_str = ingredients_parts.join(";");
            
            writer.write_record(&[
                food.name(),
                &keywords,
                &food.calories_per_serving().to_string(),
                &ingredients_str,
            ])?;
        }
        
        writer.flush()?;
        Ok(())
    }

    /// Adds a basic food to the database
    pub fn add_basic_food(&mut self, food: BasicFood) {
        let name = food.name().to_string();
        self.basic_foods.insert(name, food);
    }

    /// Adds a composite food to the database
    pub fn add_composite_food(&mut self, food: CompositeFood) {
        let name = food.name().to_string();
        self.composite_foods.insert(name, food);
    }

    /// Gets a basic food by name
    pub fn get_basic_food(&self, name: &str) -> Option<&BasicFood> {
        self.basic_foods.get(name)
    }

    /// Gets a composite food by name
    pub fn get_composite_food(&self, name: &str) -> Option<&CompositeFood> {
        self.composite_foods.get(name)
    }

    /// Gets a mutable composite food by name
    pub fn get_composite_food_mut(&mut self, name: &str) -> Option<&mut CompositeFood> {
        self.composite_foods.get_mut(name)
    }

    /// Gets a list of all basic foods
    pub fn list_basic_foods(&self) -> Vec<&BasicFood> {
        self.basic_foods.values().collect()
    }

    /// Gets a list of all composite foods
    pub fn list_composite_foods(&self) -> Vec<&CompositeFood> {
        self.composite_foods.values().collect()
    }
    
    /// Search for foods by name or keywords
    pub fn search_foods(&self, query: &str) -> (Vec<&BasicFood>, Vec<&CompositeFood>) {
        let query = query.to_lowercase();
        
        let basic_matches: Vec<&BasicFood> = self.basic_foods.values()
            .filter(|food| {
                food.name().to_lowercase().contains(&query) || 
                food.keywords().iter().any(|k| k.to_lowercase().contains(&query))
            })
            .collect();
            
        let composite_matches: Vec<&CompositeFood> = self.composite_foods.values()
            .filter(|food| {
                food.name().to_lowercase().contains(&query) || 
                food.keywords().iter().any(|k| k.to_lowercase().contains(&query))
            })
            .collect();
            
        (basic_matches, composite_matches)
    }
}

// Implement FoodProvider for FoodDatabase
impl FoodProvider for FoodDatabase {
    fn get_basic_food(&self, name: &str) -> Option<&dyn Food> {
        self.basic_foods.get(name).map(|food| food as &dyn Food)
    }
    
    fn get_composite_food(&self, name: &str) -> Option<&dyn Food> {
        self.composite_foods.get(name).map(|food| food as &dyn Food)
    }
}