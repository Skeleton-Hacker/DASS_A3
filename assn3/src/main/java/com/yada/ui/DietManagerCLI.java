package com.yada.ui;

import com.yada.model.*;
import com.yada.database.DatabaseManager;
import com.yada.command.*;
import com.yada.calculator.*;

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
        initializeCalorieCalculator();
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
        System.out.println("1. Basal Metabolic Rate (BMR)");
        System.out.println("2. Activity-Based");
        int choice = scanner.nextInt();
        calorieCalculator = choice == 1 
            ? CalorieCalculatorFactory.getCalculator(CalorieCalculatorFactory.CalculatorType.BMR)
            : CalorieCalculatorFactory.getCalculator(CalorieCalculatorFactory.CalculatorType.ACTIVITY_BASED);
    }

    public void run() {
        while (true) {
            displayMainMenu();
            int choice = scanner.nextInt();
            // Consume the newline after an integer input
            scanner.nextLine();
            switch (choice) {
                case 1 -> addFoodToLog();
                case 2 -> viewDailyLog(LocalDate.now());
                case 3 -> checkCalorieGoal();
                case 4 -> undoLastAction();
                case 5 -> saveAndExit();
                case 6 -> System.exit(0);
                case 7 -> addNewBasicFood();
                case 8 -> defineNewCompositeFood();
                case 9 -> selectUpdateDailyLog();
                case 10 -> updateDietGoalProfile();
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n--- YADA Diet Manager ---");
        System.out.println("1. Add Food to Log (Today)");
        System.out.println("2. View Daily Log (Today)");
        System.out.println("3. Check Calorie Goal (Today)");
        System.out.println("4. Undo Last Action");
        System.out.println("5. Save and Exit");
        System.out.println("6. Exit Without Saving");
        System.out.println("7. Add New Basic Food");
        System.out.println("8. Define New Composite Food");
        System.out.println("9. Manage Daily Log by Date");
        System.out.println("10. Update Diet Goal Profile");
        System.out.print("Choose an option: ");
    }

    // Existing functionality for adding food to today's log
    private void addFoodToLog() {
        List<Food> availableFoods = new ArrayList<>();
        availableFoods.addAll(databaseManager.getBasicFoods());
        availableFoods.addAll(databaseManager.getCompositeFoods());
        if (availableFoods.isEmpty()) {
            System.out.println("No foods available. Please add some basic foods first.");
            return;
        }
        System.out.println("Available Foods:");
        for (int i = 0; i < availableFoods.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, availableFoods.get(i).getIdentifier());
        }
        System.out.print("Select food (number): ");
        int foodChoice = scanner.nextInt() - 1;
        System.out.print("Enter number of servings: ");
        double servings = scanner.nextDouble();
        DailyLog currentLog = databaseManager.getDailyLog(LocalDate.now());
        AddFoodCommand command = new AddFoodCommand(currentLog, availableFoods.get(foodChoice), servings);
        commandManager.executeCommand(command);
        System.out.println("Food added to log successfully!");
    }

    // Viewing today's log (or for a given date)
    private void viewDailyLog(LocalDate date) {
        DailyLog log = databaseManager.getDailyLog(date);
        System.out.println("Daily Log for " + date);
        if (log.getEntries().isEmpty()) {
            System.out.println("No entries found.");
        } else {
            for (DailyLog.LogEntry entry : log.getEntries()) {
                System.out.printf("%s: %.2f servings (%.2f calories)\n",
                        entry.getFood().getIdentifier(),
                        entry.getServings(),
                        entry.getFood().getCaloriesPerServing() * entry.getServings());
            }
        }
    }

    // Check calorie goal for today
    private void checkCalorieGoal() {
        DailyLog currentLog = databaseManager.getDailyLog(LocalDate.now());
        double targetCalories = calorieCalculator.calculateCalories(userProfile);
        double consumedCalories = currentLog.getTotalCalories();
        double difference = targetCalories - consumedCalories;
        System.out.println("Calorie Goal Summary:");
        System.out.printf("Target Calories: %.2f\n", targetCalories);
        System.out.printf("Consumed Calories: %.2f\n", consumedCalories);
        System.out.printf("Remaining Calories: %.2f\n", difference);
    }

    // Undo last action
    private void undoLastAction() {
        if (commandManager.canUndo()) {
            commandManager.undo();
            System.out.println("Last action undone successfully!");
        } else {
            System.out.println("No actions to undo.");
        }
    }

    // Save and exit
    private void saveAndExit() {
        databaseManager.saveDatabase();
        System.out.println("Database saved successfully. Exiting...");
        System.exit(0);
    }

    // New functionality: Add new basic food via UI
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

    // New functionality: Define new composite food via UI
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
            System.out.print("Select food (number) for component " + (i + 1) + ": ");
            int foodChoice = scanner.nextInt() - 1;
            System.out.print("Enter number of servings for this component: ");
            double servings = scanner.nextDouble();
            builder.addComponent(availableFoods.get(foodChoice), servings);
        }
        scanner.nextLine(); // consume newline
        CompositeFood compositeFood = builder.build();
        databaseManager.addCompositeFood(compositeFood);
        System.out.println("New composite food defined successfully!");
    }

    // New functionality: Manage daily log for a specific date (view, add, delete, update)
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
        System.out.println("Available Foods:");
        for (int i = 0; i < availableFoods.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, availableFoods.get(i).getIdentifier());
        }
        System.out.print("Select food (number): ");
        int foodChoice = scanner.nextInt() - 1;
        System.out.print("Enter number of servings: ");
        double servings = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        log.addFood(availableFoods.get(foodChoice), servings);
        System.out.println("Food added to log.");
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

    // New functionality: Update the diet goal profile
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
        int activityChoice = scanner.nextInt();
        scanner.nextLine();
        if (activityChoice >= 1 && activityChoice <= levels.length) {
            userProfile.setActivityLevel(levels[activityChoice - 1]);
        }
        System.out.println("Profile updated successfully.");
    }

    // Helper methods for input validation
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

    public static void main(String[] args) {
        new DietManagerCLI().run();
    }
}
