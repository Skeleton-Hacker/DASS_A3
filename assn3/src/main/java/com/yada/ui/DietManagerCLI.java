package com.yada.ui;

import com.yada.model.*;
import com.yada.database.DatabaseManager;
import com.yada.command.*;
import com.yada.calculator.*;
import com.yada.calculator.CalorieCalculatorFactory.CalculatorType;
import com.yada.service.FoodDataService;
import com.yada.service.FoodDataServiceFactory;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class DietManagerCLI {
    private DatabaseManager databaseManager;
    private CommandManager commandManager;
    private DietGoalProfile userProfile;
    private CalorieCalculator calorieCalculator;
    private Scanner scanner;

    public DietManagerCLI() {
        databaseManager = DatabaseManager.getInstance();
        commandManager = new CommandManager();
        scanner = new Scanner(System.in);
        initializeUserProfile();
        initializeCalorieCalculator(); // Now offers 4 methods
    }

    private void initializeUserProfile() {
        System.out.println("--- Diet Goal Profile Setup ---");
        // Gender input
        DietGoalProfile.Gender gender = promptForGender();
        // Height input
        double height = promptForHeight();
        // Age input
        int age = promptForAge();
        // Weight input
        double weight = promptForWeight();
        // Activity level input
        DietGoalProfile.ActivityLevel activityLevel = promptForActivityLevel();
        // Create profile
        userProfile = new DietGoalProfile.Builder()
            .gender(gender)
            .height(height)
            .age(age)
            .weight(weight)
            .activityLevel(activityLevel)
            .build();
    }

    private void initializeCalorieCalculator() {
        System.out.println("Select Calorie Calculation Method:");
        System.out.println("1. BMR Calculator");
        System.out.println("2. Activity-Based Calculator");
        System.out.println("3. Mifflin-St Jeor");
        System.out.println("4. Harris-Benedict");
        System.out.print("Enter your choice (1-4): ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // consume leftover newline

        switch (choice) {
            case 1 -> this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.BMR);
            case 2 -> this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.ACTIVITY_BASED);
            case 3 -> this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.MIFFLIN_ST_JEOR);
            case 4 -> this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.HARRIS_BENEDICT);
            default -> {
                System.out.println("Invalid choice, defaulting to BMR Calculator.");
                this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.BMR);
            }
        }
    }

    public void run() {
        while (true) {
            displayMainMenu();
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            switch (choice) {
                case 1 -> selectDateAndAddFood();
                case 2 -> selectDateAndViewLog();
                case 3 -> checkCalorieGoalForDate();
                case 4 -> undoLastAction();
                case 5 -> saveAndExit();
                case 6 -> System.exit(0);
                case 7 -> addNewBasicFood();
                case 8 -> defineNewCompositeFood();
                case 9 -> selectUpdateDailyLog();
                case 10 -> updateDietGoalProfile();
                case 11 -> saveDatabase();
                case 12 -> handleImportFood();
                case 13 -> updateDailyUserProfile(promptForDate());
                case 14 -> switchCalorieCalculationMethod(); // <-- New option to switch method
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n--- YADA Diet Manager ---");
        System.out.println("1. Add Food to Log");
        System.out.println("2. View Daily Log");
        System.out.println("3. Check Calorie Goal");
        System.out.println("4. Undo Last Action");
        System.out.println("5. Save and Exit");
        System.out.println("6. Exit Without Saving");
        System.out.println("7. Add New Basic Food");
        System.out.println("8. Define New Composite Food");
        System.out.println("9. Manage Daily Log by Date");
        System.out.println("10. Update Diet Goal Profile");
        System.out.println("11. Save Database");
        System.out.println("12. Import Food from Online Database");
        System.out.println("13. Update Daily User Profile");
        System.out.println("14. Switch Calorie Calculation Method"); // <-- Add new menu line
        System.out.print("Choose an option: ");
    }

    /**
     * Allows the user to switch calculation methods any time.
     */
    private void switchCalorieCalculationMethod() {
        System.out.println("Select New Calorie Calculation Method:");
        System.out.println("1. BMR Calculator");
        System.out.println("2. Activity-Based Calculator");
        System.out.println("3. Mifflin-St Jeor");
        System.out.println("4. Harris-Benedict");
        System.out.print("Enter your choice (1-4): ");
        
        int choice = scanner.nextInt();
        scanner.nextLine(); // consume leftover newline
        
        switch (choice) {
            case 1 -> this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.BMR);
            case 2 -> this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.ACTIVITY_BASED);
            case 3 -> this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.MIFFLIN_ST_JEOR);
            case 4 -> this.calorieCalculator = CalorieCalculatorFactory.getCalculator(CalculatorType.HARRIS_BENEDICT);
            default -> {
                System.out.println("Invalid choice; no change made.");
                return;
            }
        }
        System.out.println("Switched to " + this.calorieCalculator.getCalculatorName() + " successfully!");
    }

    private void saveDatabase() {
        databaseManager.saveDatabase();
        System.out.println("Database saved successfully.");
    }

    private LocalDate promptForDate() {
        while (true) {
            System.out.println("Select date option:");
            System.out.println("1. Today");
            System.out.println("2. Enter specific date");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            if (choice == 1) {
                return LocalDate.now();
            } else if (choice == 2) {
                System.out.print("Enter date (YYYY-MM-DD): ");
                String dateStr = scanner.nextLine().trim();
                try {
                    return LocalDate.parse(dateStr);
                } catch (Exception e) {
                    System.out.println("Invalid date format. Please try again.");
                }
            } else {
                System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void selectDateAndAddFood() {
        LocalDate date = promptForDate();
        addFoodToLog(date);
    }

    private void selectDateAndViewLog() {
        LocalDate date = promptForDate();
        viewDailyLog(date);
    }

    private void checkCalorieGoalForDate() {
        LocalDate date = promptForDate();
        checkCalorieGoal(date);
    }

    private void addFoodToLog(LocalDate date) {
        List<Food> availableFoods = new ArrayList<>();
        availableFoods.addAll(databaseManager.getBasicFoods());
        availableFoods.addAll(databaseManager.getCompositeFoods());
        
        if (availableFoods.isEmpty()) {
            System.out.println("No foods available. Please add some basic foods first.");
            return;
        }
        
        System.out.println("How would you like to select a food?");
        System.out.println("1. Show all foods");
        System.out.println("2. Filter by keywords (match ANY)");
        System.out.println("3. Filter by keywords (match ALL)");
        System.out.print("Enter your choice: ");
        
        int selectionMethod = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        List<Food> filteredFoods = availableFoods;
        
        // Filter by keywords if requested
        if (selectionMethod == 2 || selectionMethod == 3) {
            System.out.print("Enter keywords separated by spaces: ");
            String keywordsInput = scanner.nextLine().trim();
            String[] keywords = keywordsInput.split("\\s+");
            
            boolean matchAll = (selectionMethod == 3);
            filteredFoods = filterFoodsByKeywords(availableFoods, keywords, matchAll);
            
            if (filteredFoods.isEmpty()) {
                System.out.println("No foods match your keywords. Showing all foods instead.");
                filteredFoods = availableFoods;
            } else {
                System.out.println("Found " + filteredFoods.size() + " foods matching your criteria:");
            }
        }
        
        // Display the filtered foods
        for (int i = 0; i < filteredFoods.size(); i++) {
            Food food = filteredFoods.get(i);
            System.out.printf("%d. %s (Keywords: %s, Calories: %.2f)\n", 
                i + 1, 
                food.getIdentifier(), 
                String.join(", ", food.getKeywords()),
                food.getCaloriesPerServing());
        }
        
        System.out.print("Select food (number): ");
        int foodChoice = scanner.nextInt() - 1;
        
        if (foodChoice < 0 || foodChoice >= filteredFoods.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        
        System.out.print("Enter number of servings: ");
        double servings = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        
        DailyLog currentLog = databaseManager.getDailyLog(date);
        AddFoodCommand command = new AddFoodCommand(currentLog, filteredFoods.get(foodChoice), servings);
        commandManager.executeCommand(command);
        System.out.println("Food added to log for " + date + " successfully!");
    }

    private void viewDailyLog(LocalDate date) {
        DailyLog log = databaseManager.getDailyLog(date);
        List<DailyLog.LogEntry> entries = log.getEntries();
        
        System.out.println("\n--- Daily Log for " + date + " ---");
        if (entries.isEmpty()) {
            System.out.println("No entries for this date.");
            return;
        }
        
        double totalCalories = 0;
        for (int i = 0; i < entries.size(); i++) {
            DailyLog.LogEntry entry = entries.get(i);
            Food food = entry.getFood();
            double servings = entry.getServings();
            double calories = food.getCaloriesPerServing() * servings;
            totalCalories += calories;
            
            System.out.printf("%d. %s (%.2f servings): %.2f calories\n", 
                i + 1, food.getIdentifier(), servings, calories);
        }
        
        System.out.printf("Total Calories: %.2f\n", totalCalories);
    }

    private void checkCalorieGoal(LocalDate date) {
        DailyLog log = databaseManager.getDailyLog(date);
        double targetCalories = calorieCalculator.calculateCalories(userProfile);
        double consumedCalories = log.getTotalCalories();
        double difference = targetCalories - consumedCalories;
        
        System.out.println("Calorie Goal Summary for " + date + ":");
        System.out.printf("Target Calories: %.2f\n", targetCalories);
        System.out.printf("Consumed Calories: %.2f\n", consumedCalories);
        System.out.printf("Remaining Calories: %.2f\n", difference);
    }

    private void undoLastAction() {
        if (commandManager.canUndo()) {
            commandManager.undo();
            System.out.println("Last action undone successfully!");
        } else {
            System.out.println("No actions to undo.");
        }
    }

    private void saveAndExit() {
        databaseManager.saveDatabase();
        System.out.println("Database saved successfully. Exiting...");
        System.exit(0);
    }

    private void addNewBasicFood() {
        System.out.println("--- Add New Basic Food ---");
        System.out.print("Enter food identifier: ");
        String identifier = scanner.nextLine().trim();
        System.out.print("Enter keywords (separated by ';'): ");
        String keywordsInput = scanner.nextLine().trim();
        List<String> keywords = Arrays.stream(keywordsInput.split(";"))
                                      .map(String::trim)
                                      .collect(Collectors.toList());
        System.out.print("Enter calories per serving: ");
        double calories = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        BasicFood newFood = new BasicFood.Builder()
                .identifier(identifier)
                .keywords(keywords)
                .caloriesPerServing(calories)
                .build();
        databaseManager.addBasicFood(newFood);
        System.out.println("New basic food added successfully!");
    }

    private void defineNewCompositeFood() {
    System.out.println("--- Define New Composite Food ---");
    System.out.print("Enter composite food identifier: ");
    String identifier = scanner.nextLine().trim();
    System.out.print("Enter keywords (separated by ';'): ");
    String keywordsInput = scanner.nextLine().trim();
    List<String> keywords = Arrays.stream(keywordsInput.split(";"))
                                  .map(String::trim)
                                  .collect(Collectors.toList());
    CompositeFood.Builder builder = new CompositeFood.Builder()
            .identifier(identifier)
            .keywords(keywords);
    List<Food> availableFoods = new ArrayList<>();
    availableFoods.addAll(databaseManager.getBasicFoods());
    availableFoods.addAll(databaseManager.getCompositeFoods());
    if (availableFoods.isEmpty()) {
        System.out.println("No available foods to use as components.");
        return;
    }
    System.out.println("Available Foods:");
    for (int i = 0; i < availableFoods.size(); i++) {
        System.out.printf("%d. %s\n", i + 1, availableFoods.get(i).getIdentifier());
    }
    System.out.print("Enter number of components to add: ");
    int count = scanner.nextInt();
    for (int i = 0; i < count; i++) {
        int foodChoice = -1;
        while (true) {
            System.out.print("Select food (number) for component " + (i + 1) + ": ");
            foodChoice = scanner.nextInt() - 1; // Convert 1-based input to 0-based index
            if (foodChoice >= 0 && foodChoice < availableFoods.size()) {
                break; // Valid input, exit the loop
            } else {
                System.out.println("[ERROR] Invalid selection. Please select a valid food number.");
            }
        }
        System.out.print("Enter number of servings for this component: ");
        double servings = scanner.nextDouble();
        builder.addComponent(availableFoods.get(foodChoice), servings);
    }
    scanner.nextLine(); // consume newline
    CompositeFood compositeFood = builder.build();
    databaseManager.addCompositeFood(compositeFood);
    System.out.println("New composite food defined successfully!");
 }

    private void selectUpdateDailyLog() {
        System.out.println("--- Manage Daily Log by Date ---");
        System.out.print("Enter date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }
        DailyLog log = databaseManager.getDailyLog(date);
        viewDailyLog(date);
        System.out.println("Options: ");
        System.out.println("1. Add food");
        System.out.println("2. Delete food");
        System.out.println("3. Update servings");
        System.out.println("4. Return to main menu");
        System.out.print("Choose an option: ");
        int option = scanner.nextInt();
        scanner.nextLine(); // consume newline
        switch (option) {
            case 1 -> addFoodToSpecificLog(log);
            case 2 -> deleteFoodFromLog(log);
            case 3 -> updateServingsInLog(log);
            default -> System.out.println("Returning to main menu.");
        }
    }

    private void addFoodToSpecificLog(DailyLog log) {
        List<Food> availableFoods = new ArrayList<>();
        availableFoods.addAll(databaseManager.getBasicFoods());
        availableFoods.addAll(databaseManager.getCompositeFoods());
        
        if (availableFoods.isEmpty()) {
            System.out.println("No available foods.");
            return;
        }
        
        System.out.println("How would you like to select a food?");
        System.out.println("1. Show all foods");
        System.out.println("2. Filter by keywords (match ANY)");
        System.out.println("3. Filter by keywords (match ALL)");
        System.out.print("Enter your choice: ");
        
        int selectionMethod = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        List<Food> filteredFoods = availableFoods;
        
        // Filter by keywords if requested
        if (selectionMethod == 2 || selectionMethod == 3) {
            System.out.print("Enter keywords separated by spaces: ");
            String keywordsInput = scanner.nextLine().trim();
            String[] keywords = keywordsInput.split("\\s+");
            
            boolean matchAll = (selectionMethod == 3);
            filteredFoods = filterFoodsByKeywords(availableFoods, keywords, matchAll);
            
            if (filteredFoods.isEmpty()) {
                System.out.println("No foods match your keywords. Showing all foods instead.");
                filteredFoods = availableFoods;
            } else {
                System.out.println("Found " + filteredFoods.size() + " foods matching your criteria:");
            }
        }
        
        // Display the filtered foods
        for (int i = 0; i < filteredFoods.size(); i++) {
            Food food = filteredFoods.get(i);
            System.out.printf("%d. %s (Keywords: %s, Calories: %.2f)\n", 
                i + 1, 
                food.getIdentifier(), 
                String.join(", ", food.getKeywords()),
                food.getCaloriesPerServing());
        }
        
        System.out.print("Select food (number): ");
        int foodChoice = scanner.nextInt() - 1;
        
        if (foodChoice < 0 || foodChoice >= filteredFoods.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        
        System.out.print("Enter number of servings: ");
        double servings = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        
        log.addFood(filteredFoods.get(foodChoice), servings);
        System.out.println("Food added to log for " + log.getDate() + ".");
    }

    private void deleteFoodFromLog(DailyLog log) {
        List<DailyLog.LogEntry> entries = log.getEntries();
        if (entries.isEmpty()) {
            System.out.println("No entries to delete.");
            return;
        }
        System.out.print("Select entry number to delete: ");
        int entryNum = scanner.nextInt() - 1;
        scanner.nextLine();
        if (entryNum < 0 || entryNum >= entries.size()) {
            System.out.println("Invalid entry number.");
            return;
        }
        DailyLog.LogEntry entry = entries.get(entryNum);
        log.removeFood(entry.getFood());
        System.out.println("Food entry deleted.");
    }

    private void updateServingsInLog(DailyLog log) {
        List<DailyLog.LogEntry> entries = log.getEntries();
        if (entries.isEmpty()) {
            System.out.println("No entries to update.");
            return;
        }
        System.out.print("Select entry number to update: ");
        int entryNum = scanner.nextInt() - 1;
        scanner.nextLine();
        if (entryNum < 0 || entryNum >= entries.size()) {
            System.out.println("Invalid entry number.");
            return;
        }
        DailyLog.LogEntry entry = entries.get(entryNum);
        System.out.printf("Current servings for %s: %.2f\n", entry.getFood().getIdentifier(), entry.getServings());
        System.out.print("Enter new number of servings: ");
        double newServings = scanner.nextDouble();
        scanner.nextLine();
        // Remove old entry and add updated entry
        log.removeFood(entry.getFood());
        log.addFood(entry.getFood(), newServings);
        System.out.println("Servings updated.");
    }

    private void updateDietGoalProfile() {
        System.out.println("--- Update Diet Goal Profile ---");
        System.out.println("Current Profile: ");
        System.out.printf("Gender: %s, Height: %.2f, Age: %d, Weight: %.2f, Activity Level: %s\n",
                userProfile.getGender(), userProfile.getHeight(), userProfile.getAge(),
                userProfile.getWeight(), userProfile.getActivityLevel());
        System.out.println("Enter new values (or press Enter to skip):");
        System.out.print("New Gender (MALE/FEMALE): ");
        String genderInput = scanner.nextLine().trim();
        if (!genderInput.isEmpty()) {
            try {
                userProfile.setGender(DietGoalProfile.Gender.valueOf(genderInput.toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid gender input.");
            }
        }
        System.out.print("New Height (cm): ");
        String heightInput = scanner.nextLine().trim();
        if (!heightInput.isEmpty()) {
            try {
                double height = Double.parseDouble(heightInput);
                userProfile.setHeight(height);
            } catch (NumberFormatException e) {
                System.out.println("Invalid height input.");
            }
        }
        System.out.print("New Age: ");
        String ageInput = scanner.nextLine().trim();
        if (!ageInput.isEmpty()) {
            try {
                int age = Integer.parseInt(ageInput);
                userProfile.setAge(age);
            } catch (NumberFormatException e) {
                System.out.println("Invalid age input.");
            }
        }
        System.out.print("New Weight (kg): ");
        String weightInput = scanner.nextLine().trim();
        if (!weightInput.isEmpty()) {
            try {
                double weight = Double.parseDouble(weightInput);
                userProfile.setWeight(weight);
            } catch (NumberFormatException e) {
                System.out.println("Invalid weight input.");
            }
        }
        System.out.println("Select new Activity Level (or 0 to keep current):");
        DietGoalProfile.ActivityLevel[] levels = DietGoalProfile.ActivityLevel.values();
        for (int i = 0; i < levels.length; i++) {
            System.out.printf("%d. %s\n", i + 1, levels[i]);
        }
        try {
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                int activityChoice = Integer.parseInt(input);
                if (activityChoice >= 1 && activityChoice <= levels.length) {
                    userProfile.setActivityLevel(levels[activityChoice - 1]);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Activity level not changed.");
        }
        System.out.println("Profile updated successfully.");
    }

    private DietGoalProfile.Gender promptForGender() {
        while (true) {
            System.out.print("Enter gender (MALE/FEMALE): ");
            try {
                return DietGoalProfile.Gender.valueOf(scanner.next().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid gender. Please try again.");
            } finally {
                scanner.nextLine(); // clear buffer
            }
        }
    }

    private double promptForHeight() {
        while (true) {
            System.out.print("Enter height (cm): ");
            double height = scanner.nextDouble();
            scanner.nextLine();
            if (height > 0 && height < 300) {
                return height;
            }
            System.out.println("Invalid height. Please try again.");
        }
    }

    private int promptForAge() {
        while (true) {
            System.out.print("Enter age: ");
            int age = scanner.nextInt();
            scanner.nextLine();
            if (age > 0 && age < 120) {
                return age;
            }
            System.out.println("Invalid age. Please try again.");
        }
    }

    private double promptForWeight() {
        while (true) {
            System.out.print("Enter weight (kg): ");
            double weight = scanner.nextDouble();
            scanner.nextLine();
            if (weight > 0 && weight < 500) {
                return weight;
            }
            System.out.println("Invalid weight. Please try again.");
        }
    }

    private DietGoalProfile.ActivityLevel promptForActivityLevel() {
        System.out.println("Select Activity Level:");
        DietGoalProfile.ActivityLevel[] levels = DietGoalProfile.ActivityLevel.values();
        for (int i = 0; i < levels.length; i++) {
            System.out.printf("%d. %s\n", i + 1, levels[i]);
        }
        while (true) {
            System.out.print("Choose activity level (1-" + levels.length + "): ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            if (choice >= 1 && choice <= levels.length) {
                return levels[choice - 1];
            }
            System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Filters the list of foods based on keywords.
     * @param foods The list of foods to filter
     * @param keywords The keywords to match
     * @param matchAll If true, foods must match all keywords; if false, foods must match any keyword
     * @return Filtered list of foods
     */
    private List<Food> filterFoodsByKeywords(List<Food> foods, String[] keywords, boolean matchAll) {
        return foods.stream()
            .filter(food -> {
                List<String> foodKeywords = food.getKeywords();
                if (matchAll) {
                    // Must match ALL keywords
                    return Arrays.stream(keywords)
                        .allMatch(keyword -> 
                            foodKeywords.stream()
                                .anyMatch(fk -> fk.toLowerCase().contains(keyword.toLowerCase())));
                } else {
                    // Must match ANY keyword
                    return Arrays.stream(keywords)
                        .anyMatch(keyword -> 
                            foodKeywords.stream()
                                .anyMatch(fk -> fk.toLowerCase().contains(keyword.toLowerCase())));
                }
            })
            .collect(Collectors.toList());
    }

    // Complete the implementation of handleImportFood in DietManagerCLI.java
    private void handleImportFood() {
        System.out.println("\n=== Import Food from Online Database ===");
        
        // Show available services
        List<FoodDataService> services = FoodDataServiceFactory.getAvailableServices();
        System.out.println("Available data sources:");
        for (int i = 0; i < services.size(); i++) {
            System.out.println((i + 1) + ". " + services.get(i).getServiceName());
        }
        
        // Select service
        System.out.print("Select data source (1-" + services.size() + "): ");
        int serviceIndex = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        if (serviceIndex < 1 || serviceIndex > services.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        
        FoodDataService selectedService = services.get(serviceIndex - 1);
        
        // Search for food
        System.out.print("Enter search term: ");
        String query = scanner.nextLine();
        
        List<BasicFood> results = selectedService.searchFoods(query);
        
        if (results.isEmpty()) {
            System.out.println("No results found.");
            return;
        }
        
        // Display results
        System.out.println("\nFound " + results.size() + " results:");
        for (int i = 0; i < results.size(); i++) {
            BasicFood food = results.get(i);
            System.out.println((i + 1) + ". " + food.getIdentifier() + " (" + food.getCaloriesPerServing() + " calories)");
        }
        
        // Select food to import
        System.out.print("Select food to import (1-" + results.size() + ", 0 to cancel): ");
        int foodIndex = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        if (foodIndex == 0) {
            System.out.println("Import canceled.");
            return;
        }
        
        if (foodIndex < 1 || foodIndex > results.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        
        BasicFood selectedFood = results.get(foodIndex - 1);
        
        // Add to database
        DatabaseManager dbManager = DatabaseManager.getInstance();
        dbManager.addBasicFood(selectedFood);
        
        System.out.println("Food imported successfully: " + selectedFood.getIdentifier());
    }

    private void updateDailyUserProfile(LocalDate date) {
        DailyLog log = databaseManager.getDailyLog(date);
        
        // If today's log has no profile, try to copy from the previous day or fall back to the global userProfile
        DietGoalProfile oldProfile = log.getDailyProfile();
        if (oldProfile == null) {
            // A simple placeholder to "carry over" from userProfile or a previous day's log
            oldProfile = userProfile; 
        }

        System.out.println("Updating daily user info for " + date + ":");
        System.out.print("New Height (cm) [" + oldProfile.getHeight() + "]: ");
        String heightInput = scanner.nextLine().trim();
        double newHeight = heightInput.isEmpty() ? oldProfile.getHeight() : Double.parseDouble(heightInput);

        System.out.print("New Age [" + oldProfile.getAge() + "]: ");
        String ageInput = scanner.nextLine().trim();
        int newAge = ageInput.isEmpty() ? oldProfile.getAge() : Integer.parseInt(ageInput);

        System.out.print("New Weight (kg) [" + oldProfile.getWeight() + "]: ");
        String weightInput = scanner.nextLine().trim();
        double newWeight = weightInput.isEmpty() ? oldProfile.getWeight() : Double.parseDouble(weightInput);

        // Choose activity level or keep the old one
        DietGoalProfile.ActivityLevel[] levels = DietGoalProfile.ActivityLevel.values();
        System.out.println("Select Activity Level (or press Enter to keep " + oldProfile.getActivityLevel() + "):");
        for (int i = 0; i < levels.length; i++) {
            System.out.printf("%d. %s\n", i + 1, levels[i]);
        }
        System.out.print("Choice: ");
        String levelInput = scanner.nextLine().trim();
        DietGoalProfile.ActivityLevel newLevel = oldProfile.getActivityLevel();
        if (!levelInput.isEmpty()) {
            int choice = Integer.parseInt(levelInput);
            if (choice >= 1 && choice <= levels.length) {
                newLevel = levels[choice - 1];
            }
        }

        // Build a new DietGoalProfile (keeping the same gender here, or re-prompt if desired)
        DietGoalProfile updatedProfile = new DietGoalProfile.Builder()
            .gender(oldProfile.getGender())
            .height(newHeight)
            .weight(newWeight)
            .age(newAge)
            .activityLevel(newLevel)
            .build();

        log.setDailyProfile(updatedProfile);
        System.out.println("Daily user info updated for " + date);
    }

    public static void main(String[] args) {
        new DietManagerCLI().run();
    }
}
