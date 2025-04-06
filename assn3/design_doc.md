```mermaid

classDiagram
    %% Package: com.yada.ui
    class DietManagerCLI {
        -DatabaseManager databaseManager
        -CommandManager commandManager
        -DietGoalProfile userProfile
        -CalorieCalculator calorieCalculator
        -Scanner scanner
        +DietManagerCLI()
        +void run()
        +void displayMainMenu()
        +void saveDatabase()
        +void selectDateAndAddFood()
        +void selectDateAndViewLog()
        +void checkCalorieGoalForDate()
        +void undoLastAction()
        +void saveAndExit()
        +void addNewBasicFood()
        +void defineNewCompositeFood()
        +void selectUpdateDailyLog()
        +void updateDietGoalProfile()
        +void handleImportFood()
    }

    %% Package: com.yada.calculator
    class CalorieCalculator {
        <<interface>>
        +double calculateCalories(DietGoalProfile profile)
        +String getCalculatorName()
    }

    class HarrisBenedictCalculator {
        +double calculateCalories(DietGoalProfile profile)
        +String getCalculatorName()
    }

    class MifflinStJeorCalculator {
        +double calculateCalories(DietGoalProfile profile)
        +String getCalculatorName()
    }

    class CalorieCalculatorFactory {
        +static CalorieCalculator getCalculator(CalculatorType type)
    }

    class CalculatorType {
        <<enum>>
        HARRIS_BENEDICT
        MIFFLIN_ST_JEOR
    }

    %% Package: com.yada.command
    class Command {
        <<interface>>
        +void execute()
        +void undo()
    }

    class AddFoodCommand {
        -DailyLog dailyLog
        -Food food
        -double servings
        -Stack<Integer> addedIndexes
        +AddFoodCommand(DailyLog dailyLog, Food food, double servings)
        +void execute()
        +void undo()
    }

    class RemoveFoodCommand {
        -DailyLog dailyLog
        -int index
        -Food removedFood
        -double removedServings
        -boolean executed
        +RemoveFoodCommand(DailyLog dailyLog, int index)
        +RemoveFoodCommand(DailyLog dailyLog, Food food)
        +void execute()
        +void undo()
    }

    class CommandManager {
        -Stack<Command> commandHistory
        -Stack<Command> redoStack
        +void executeCommand(Command command)
        +void undo()
        +void redo()
        +void clearHistory()
        +boolean canUndo()
        +boolean canRedo()
    }

    %% Package: com.yada.database
    class DatabaseManager {
        -static DatabaseManager instance
        -List<BasicFood> basicFoods
        -List<CompositeFood> compositeFoods
        -Map<LocalDate, DailyLog> dailyLogs
        +static synchronized DatabaseManager getInstance()
        +boolean loadDatabase()
        +void saveDatabase()
        +void addBasicFood(BasicFood food)
        +void addCompositeFood(CompositeFood food)
        +void addDailyLog(DailyLog log)
        +Food findFoodById(String identifier)
        +DailyLog getDailyLog(LocalDate date)
        +DailyLog getExistingDailyLog(LocalDate date)
        +List<BasicFood> getBasicFoods()
        +List<CompositeFood> getCompositeFoods()
        +List<Food> findFoodsByKeywords(List<String> keywords, SearchMode mode)
    }

    class SearchMode {
        <<enum>>
        ANY
        ALL
    }

    %% Package: com.yada.model
    class Food {
        <<abstract>>
        +String getIdentifier()
        +double getCaloriesPerServing()
        +List<String> getKeywords()
    }

    class BasicFood {
        -double caloriesPerServing
        +BasicFood(String identifier, List<String> keywords, double caloriesPerServing)
        +double getCaloriesPerServing()
    }

    class CompositeFood {
        -List<FoodComponent> components
        +CompositeFood(String identifier, List<String> keywords)
        +void addComponent(Food food, double servings)
        +double getCaloriesPerServing()
        +List<FoodComponent> getComponents()
    }

    class FoodComponent {
        -Food food
        -double servings
        +Food getFood()
        +double getServings()
    }

    class DailyLog {
        -LocalDate date
        -List<LogEntry> entries
        -DietGoalProfile dailyProfile
        +DailyLog(LocalDate date)
        +void addFood(Food food, double servings)
        +void removeFood(int index)
        +void removeFood(Food food)
        +void updateServings(int index, double newServings)
        +void setDailyProfile(DietGoalProfile profile)
        +DietGoalProfile getDailyProfile()
        +double getTotalCalories()
        +LocalDate getDate()
        +List<LogEntry> getEntries()
    }

    class LogEntry {
        -Food food
        -double servings
        +LogEntry(Food food, double servings)
        +Food getFood()
        +double getServings()
        +void setServings(double servings)
    }

    class DietGoalProfile {
        -double weight
        -double height
        -int age
        -Gender gender
        -ActivityLevel activityLevel
        +double getWeight()
        +double getHeight()
        +int getAge()
        +Gender getGender()
        +ActivityLevel getActivityLevel()
    }

    class Gender {
        <<enum>>
        MALE
        FEMALE
    }

    class ActivityLevel {
        <<enum>>
        DEFAULT
        SEDENTARY
        LIGHTLY_ACTIVE
        MODERATELY_ACTIVE
        VERY_ACTIVE
        EXTRA_ACTIVE
    }

    %% Package: com.yada.service
    class FoodDataService {
        <<interface>>
        +List<BasicFood> searchFoods(String query)
        +String getServiceName()
    }

    class UsdaFoodDataService {
        -boolean useOfflineMode
        +void setOfflineMode(boolean offlineMode)
        +List<BasicFood> searchFoods(String query)
        +String getServiceName()
    }

    class FoodDataServiceFactory {
        -static List<FoodDataService> registeredServices
        +static void registerService(FoodDataService service)
        +static List<FoodDataService> getAvailableServices()
    }

    %% Relationships
    DietManagerCLI --> DatabaseManager : uses
    DietManagerCLI --> CommandManager : uses
    DietManagerCLI --> CalorieCalculator : uses
    DietManagerCLI --> DietGoalProfile : uses
    DietManagerCLI --> FoodDataService : uses
    CalorieCalculator <|.. HarrisBenedictCalculator
    CalorieCalculator <|.. MifflinStJeorCalculator
    CalorieCalculatorFactory --> CalorieCalculator : creates
    CalorieCalculatorFactory --> CalculatorType : uses
    Command <|.. AddFoodCommand
    Command <|.. RemoveFoodCommand
    CommandManager --> Command : manages
    DatabaseManager --> BasicFood : manages
    DatabaseManager --> CompositeFood : manages
    DatabaseManager --> DailyLog : manages
    DatabaseManager --> SearchMode : uses
    Food <|-- BasicFood
    Food <|-- CompositeFood
    CompositeFood --> FoodComponent : contains
    DailyLog --> LogEntry : contains
    DietGoalProfile --> Gender : uses
    DietGoalProfile --> ActivityLevel : uses
    FoodDataService <|.. UsdaFoodDataService
    FoodDataServiceFactory --> FoodDataService : manages
```
