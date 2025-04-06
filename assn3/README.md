# Diet Manager Application

Tejasvini Ramaswamy - 2023113016 <br>
Yajat Rangnekar - 2023114008

---

This project is a command-line diet management application that enables users to log foods, manage daily logs, and update their dietary goal profiles. The application stores basic and composite foods, calculates calories, and persistently saves the data in CSV files.

## Overview

- **Daily Log Management:**  
  Users can add basic or composite foods to their daily log. When a new date is selected, the daily log “inherits” a default profile (gender, height, age, weight, and activity level) from the previous day if one is available.

- **Diet Goal/Profile Management:**  
  - **Full Update (via option 9):** Prompts for all five parameters (gender, height, age, weight, and activity level) to update the daily profile.  
  - **Partial Update (via option 12):** Typically allows updating only the changeable fields (age, weight, and activity level), while keeping gender and height constant.

- **Undo Functionality:**  
  The command pattern is used (e.g. in the RemoveFoodCommand) to allow undoing recent actions. Note that the undo history is maintained only in memory, so when the program terminates the history is lost.
  

- **Calorie Calculation:**  
  Users can choose between different calorie calculation methods (e.g. Mifflin-St Jeor, Harris-Benedict). The selected calculator is used to check against the user’s logged consumption.

- **Data Persistence:**  
  The application persists its data (basic foods, composite foods, and daily logs) using CSV files stored in a local `data` directory.

## Directory Structure

```
assn3/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── yada/
│   │               ├── calculator/
│   │               │   ├── CalorieCalculator.java
│   │               │   ├── CalorieCalculatorFactory.java
│   │               │   ├── HarrisBenedictCalculator.java
│   │               │   └── MifflinStJeorCalculator.java
│   │               ├── command/
│   │               │   ├── AddFoodCommand.java
│   │               │   ├── Command.java
│   │               │   ├── CommandManager.java
│   │               │   └── RemoveFoodCommand.java
│   │               ├── database/
│   │               │   ├── DatabaseManager.java
│   │               │   └── FoodDatabase.java
│   │               ├── model/
│   │               │   ├── BasicFood.java
│   │               │   ├── CompositeFood.java
│   │               │   ├── DailyLog.java
│   │               │   └── DietGoalProfile.java
│   │               ├── service/
│   │               │   ├── ChipotleFoodDataService.java
│   │               │   └── UsdaFoodDataService.java
│   │               └── ui/
│   │                   └── DietManagerCLI.java
│   └── test/
│       └── java/
│           └── com/
│               └── yada/
│                   ├── calculator/
│                   ├── command/
│                   ├── database/
│                   ├── integration/
│                   ├── model/
│                   └── service/
└── data/ (CSV files are stored here)
```

## Running the Application

1. **Compile the Sources:**  
   From the root folder, run:
   ```
   mvn -e clean package -DskipTests
   ```

2. **Run the Application:**  
   To start the application, use:
   ```
   mvn exec:java -Dexec.mainClass="com.yada.ui.DietManagerCLI"
   ```

3. **Using the Application:**  
   - A main menu is displayed with options to add food entries, view logs, update profiles, import food data, and so on.  
   - When a new daily log is created, if no profile is set the application attempts to populate it by seeding from the previous day.
   - All changes (except for undo history) are saved when you use the "Save Database" option.

## Running Tests

The application includes unit tests for key functionality.

1. **Run Tests**
    ```
    mvn -e clean package 
    ```

## Features and Implementation Details

- **Default Daily Profile:**  
  In the `DatabaseManager.getDailyLog(LocalDate date)` method, when a log is requested the code checks if a daily profile exists. If not, it retrieves the previous day’s log to carry over the profile.

- **Undo Mechanism:**  
  The command classes (e.g. `RemoveFoodCommand`) store the necessary information to undo an action. However, since these command objects are maintained only in memory (by the `CommandManager`), the undo history is lost when the application terminates.

- **Calorie Calculation:**  
  Calorie calculators (e.g. `MifflinStJeorCalculator` and `HarrisBenedictCalculator`) are instantiated via the `CalorieCalculatorFactory`, and the selected calculator can be switched at runtime using the CLI.

- **Data Persistence:**  
  Data (foods and logs) are stored as CSV files. The `DatabaseManager` handles reading these files during startup (via `loadDatabase()`) and writing them when the user decides to save.

## Dependencies

- Java 17 or later.
- JUnit (for testing; include on your classpath).
- No external libraries are required for the core functionality.

## Assumptions
1. The user loves CLI and doesn't want a TUI or a GUI