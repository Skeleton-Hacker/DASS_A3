mod basic_food;
mod composite_food;
mod traits;

// Re-export from sub-modules
pub use basic_food::BasicFood;
pub use composite_food::{CompositeFood, FoodProvider};
pub use traits::Food;