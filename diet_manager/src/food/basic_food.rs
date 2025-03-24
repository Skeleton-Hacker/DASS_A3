use crate::food::traits::{Food, NutritionalInfo};
use std::fmt;
use serde::{Serialize, Deserialize};

/// Represents a basic food item with nutritional information
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct BasicFood {
    /// Identifying name of the food
    name: String,
    /// Search keywords for the food
    keywords: Vec<String>,
    /// Nutrition information per serving
    nutrition: NutritionalInfo,
}

impl BasicFood {
    /// Creates a new basic food item
    pub fn new(name: &str, keywords: Vec<String>, calories: f32) -> Self {
        Self {
            name: name.to_string(),
            keywords,
            nutrition: NutritionalInfo::new(calories),
        }
    }
    
    /// Gets the nutritional information for this food
    pub fn nutrition(&self) -> &NutritionalInfo {
        &self.nutrition
    }
}

impl Food for BasicFood {
    fn name(&self) -> &str {
        &self.name
    }

    fn keywords(&self) -> &[String] {
        &self.keywords
    }

    fn calories_per_serving(&self) -> f32 {
        self.nutrition.calories
    }

    fn is_composite(&self) -> bool {
        false
    }
}

impl fmt::Display for BasicFood {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(
            f,
            "{}: {:.1} calories/serving [Keywords: {}]",
            self.name, 
            self.nutrition.calories,
            self.keywords.join(", ")
        )
    }
}

// Adding serialization support for NutritionalInfo
impl Serialize for NutritionalInfo {
    fn serialize<S>(&self, serializer: S) -> Result<S::Ok, S::Error>
    where
        S: serde::Serializer,
    {
        use serde::ser::SerializeStruct;
        let mut state = serializer.serialize_struct("NutritionalInfo", 1)?;
        state.serialize_field("calories", &self.calories)?;
        state.end()
    }
}

// Adding deserialization support for NutritionalInfo
impl<'de> Deserialize<'de> for NutritionalInfo {
    fn deserialize<D>(deserializer: D) -> Result<Self, D::Error>
    where
        D: serde::Deserializer<'de>,
    {
        #[derive(Deserialize)]
        struct NutritionalInfoHelper {
            calories: f32,
        }

        let helper = NutritionalInfoHelper::deserialize(deserializer)?;
        Ok(NutritionalInfo::new(helper.calories))
    }
}