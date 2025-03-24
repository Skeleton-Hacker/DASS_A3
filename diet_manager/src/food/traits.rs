use std::fmt::Debug;

/// Trait representing common functionality for all food items
pub trait Food: Debug {
    /// Returns the identifying name of the food item
    fn name(&self) -> &str;
    
    /// Returns the list of search keywords for this food
    fn keywords(&self) -> &[String];
    
    /// Returns the calories per serving of the food item
    fn calories_per_serving(&self) -> f32;
    
    /// Returns whether the food is a composite food (made of other foods)
    fn is_composite(&self) -> bool;
    
    /// Returns the total calories for a given number of servings
    fn calories_for_servings(&self, servings: f32) -> f32 {
        self.calories_per_serving() * servings
    }
    
    /// Checks if the food matches a search term
    fn matches_search(&self, term: &str) -> bool {
        let term = term.to_lowercase();
        
        // Check if search term is in the name
        if self.name().to_lowercase().contains(&term) {
            return true;
        }
        
        // Check if search term matches any keyword
        for keyword in self.keywords() {
            if keyword.to_lowercase().contains(&term) {
                return true;
            }
        }
        
        false
    }
}

/// Struct to hold nutritional information - allows for future expansion
#[derive(Debug, Clone, Copy)]
pub struct NutritionalInfo {
    pub calories: f32,
    // Future nutritional information can be added here:
    // pub protein: f32,
    // pub carbs: f32,
    // pub fat: f32,
    // pub fiber: f32,
    // pub saturated_fat: f32,
    // pub sugar: f32,
    // pub sodium: f32,
}

impl NutritionalInfo {
    /// Create new nutritional info with given calories
    pub fn new(calories: f32) -> Self {
        Self { calories }
    }
    
    /// Add another nutritional info to this one
    pub fn add(&self, other: &NutritionalInfo) -> NutritionalInfo {
        NutritionalInfo {
            calories: self.calories + other.calories,
        }
    }
    
    /// Scale nutritional info by a factor
    pub fn scale(&self, factor: f32) -> NutritionalInfo {
        NutritionalInfo {
            calories: self.calories * factor,
        }
    }
}