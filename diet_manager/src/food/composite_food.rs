use crate::food::traits::{Food, NutritionalInfo};
use std::fmt;
use serde::{Serialize, Deserialize};

/// Represents an ingredient in a composite food with a specific number of servings
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Ingredient {
    /// Name of the ingredient food (reference to actual food in database)
    pub food_name: String,
    /// Number of servings of this ingredient
    pub servings: f32,
    /// Is this ingredient a composite food?
    pub is_composite: bool,
}

/// Represents a composite food made up of multiple ingredients with specific servings
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct CompositeFood {
    /// Identifying name of the food
    name: String,
    /// Search keywords for the food
    keywords: Vec<String>,
    /// Ingredients that make up this composite food
    ingredients: Vec<Ingredient>,
    /// Pre-calculated nutrition per serving (calculated when ingredients are added)
    nutrition_per_serving: NutritionalInfo,
}

impl CompositeFood {
    /// Creates a new empty composite food
    pub fn new(name: &str, keywords: Vec<String>) -> Self {
        Self {
            name: name.to_string(),
            keywords,
            ingredients: Vec::new(),
            nutrition_per_serving: NutritionalInfo::new(0.0),
        }
    }

    /// Adds an ingredient to the composite food
    pub fn add_ingredient(&mut self, food_name: &str, servings: f32, is_composite: bool) {
        self.ingredients.push(Ingredient {
            food_name: food_name.to_string(),
            servings,
            is_composite,
        });
    }

    /// Returns a list of ingredients
    pub fn ingredients(&self) -> &[Ingredient] {
        &self.ingredients
    }
    
    /// Calculate total calories based on ingredients
    pub fn calculate_nutrition(&mut self, database: &impl FoodProvider) -> Result<(), String> {
        let mut total_calories = 0.0;
        
        for ingredient in &self.ingredients {
            let ingredient_food = if ingredient.is_composite {
                database.get_composite_food(&ingredient.food_name)
                    .ok_or_else(|| format!("Ingredient not found: {}", ingredient.food_name))?
            } else {
                database.get_basic_food(&ingredient.food_name)
                    .ok_or_else(|| format!("Ingredient not found: {}", ingredient.food_name))?
            };
            
            total_calories += ingredient_food.calories_for_servings(ingredient.servings);
        }
        
        // Store calculated nutrition
        self.nutrition_per_serving = NutritionalInfo::new(total_calories);
        Ok(())
    }
    
    /// Set pre-calculated nutrition (used when loading from database)
    pub fn set_nutrition(&mut self, calories: f32) {
        self.nutrition_per_serving = NutritionalInfo::new(calories);
    }
}

/// Interface for accessing foods from a database
pub trait FoodProvider {
    fn get_basic_food(&self, name: &str) -> Option<&dyn Food>;
    fn get_composite_food(&self, name: &str) -> Option<&dyn Food>;
}

impl Food for CompositeFood {
    fn name(&self) -> &str {
        &self.name
    }

    fn keywords(&self) -> &[String] {
        &self.keywords
    }

    fn calories_per_serving(&self) -> f32 {
        self.nutrition_per_serving.calories
    }

    fn is_composite(&self) -> bool {
        true
    }
}

impl fmt::Display for CompositeFood {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        writeln!(
            f,
            "{} (Composite): {:.1} calories/serving [Keywords: {}]",
            self.name, 
            self.nutrition_per_serving.calories,
            self.keywords.join(", ")
        )?;
        
        writeln!(f, "Ingredients:")?;
        for ingredient in &self.ingredients {
            writeln!(f, "  - {} ({} servings)", ingredient.food_name, ingredient.servings)?;
        }
        
        Ok(())
    }
}