use serde::{Serialize, Deserialize};
use std::collections::HashMap;

/// Two different methods for computing daily calorie targets
#[derive(Debug, Clone, Copy, Serialize, Deserialize)]
pub enum CalorieMethod {
    HarrisBenedict,
    MifflinStJeor,
}

/// Represents the user's data for a specific day
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct DailyProfile {
    pub date: String,
    pub age: u32,
    pub weight_kg: f32,
    pub activity_factor: f32,
    pub method: CalorieMethod,
}

/// Represents the user's overall profile
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct UserProfile {
    /// "M" or "F"
    pub gender: String,
    /// Height in centimeters
    pub height_cm: f32,
    /// A map of date -> daily profile
    pub daily_profiles: HashMap<String, DailyProfile>,
}

impl UserProfile {
    /// Create a new profile with default or initial values
    pub fn new(gender: &str, height_cm: f32) -> Self {
        Self {
            gender: gender.to_string(),
            height_cm,
            daily_profiles: HashMap::new(),
        }
    }

    /// Update or create a DailyProfile for the given date
    pub fn update_daily_profile(
        &mut self,
        date: &str,
        age: u32,
        weight_kg: f32,
        activity_factor: f32,
        method: CalorieMethod,
    ) {
        let dp = DailyProfile {
            date: date.to_string(),
            age,
            weight_kg,
            activity_factor,
            method,
        };
        self.daily_profiles.insert(date.to_string(), dp);
    }

    /// Retrieve a reference to a DailyProfile for a given date
    pub fn get_daily_profile(&self, date: &str) -> Option<&DailyProfile> {
        self.daily_profiles.get(date)
    }

    /// Compute the target calories for a given date
    /// Returns None if no DailyProfile is found for that date
    pub fn compute_target_calories(&self, date: &str) -> Option<f32> {
        let daily = self.get_daily_profile(date)?;
        Some(match daily.method {
            CalorieMethod::HarrisBenedict => self.harris_benedict(daily),
            CalorieMethod::MifflinStJeor => self.mifflin_st_jeor(daily),
        })
    }

    /// Harris-Benedict formula
    /// M: 66.5 + 13.75*W + 5.003*H - 6.755*A
    /// F: 655.1 + 9.563*W + 1.850*H - 4.676*A
    fn harris_benedict(&self, daily: &DailyProfile) -> f32 {
        if self.gender.eq_ignore_ascii_case("m") {
            let bmr = 66.5
                + (13.75 * daily.weight_kg)
                + (5.003 * self.height_cm)
                - (6.755 * daily.age as f32);
            bmr * daily.activity_factor
        } else {
            let bmr = 655.1
                + (9.563 * daily.weight_kg)
                + (1.850 * self.height_cm)
                - (4.676 * daily.age as f32);
            bmr * daily.activity_factor
        }
    }

    /// Mifflin-St Jeor formula
    /// M: (10*W) + (6.25*H) - (5*A) + 5
    /// F: (10*W) + (6.25*H) - (5*A) - 161
    fn mifflin_st_jeor(&self, daily: &DailyProfile) -> f32 {
        if self.gender.eq_ignore_ascii_case("m") {
            let bmr = (10.0 * daily.weight_kg)
                + (6.25 * self.height_cm)
                - (5.0 * daily.age as f32)
                + 5.0;
            bmr * daily.activity_factor
        } else {
            let bmr = (10.0 * daily.weight_kg)
                + (6.25 * self.height_cm)
                - (5.0 * daily.age as f32)
                - 161.0;
            bmr * daily.activity_factor
        }
    }
}
