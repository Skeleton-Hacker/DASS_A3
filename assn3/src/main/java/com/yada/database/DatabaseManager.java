package com.yada.database;

import com.yada.model.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class DatabaseManager {
    private static final String BASIC_FOODS_FILE = "src/main/resources/basic_foods.txt";
    private static final String COMPOSITE_FOODS_FILE = "src/main/resources/composite_foods.txt";
    private static final String DAILY_LOGS_FILE = "src/main/resources/daily_logs.txt";

    private List<BasicFood> basicFoods;
    private List<CompositeFood> compositeFoods;
    private Map<LocalDate, DailyLog> dailyLogs;

    // Singleton pattern
    private static DatabaseManager instance;

    private DatabaseManager() {
        basicFoods = new ArrayList<>();
        compositeFoods = new ArrayList<>();
        dailyLogs = new HashMap<>();
        loadDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public void loadDatabase() {
        loadBasicFoods();
        loadCompositeFoods();
        loadDailyLogs();
    }

    private void loadBasicFoods() {
        try (BufferedReader reader = new BufferedReader(new FileReader(BASIC_FOODS_FILE))) {
            basicFoods = reader.lines()
                .filter(line -> !line.trim().isEmpty() && !line.startsWith("#"))
                .map(this::parseBasicFood)
                .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Error loading basic foods: " + e.getMessage());
        }
    }

    private BasicFood parseBasicFood(String line) {
        String[] parts = line.split(",");
        String identifier = parts[0].trim();
        List<String> keywords = Arrays.asList(parts[1].trim().split(";"));
        double calories = Double.parseDouble(parts[2].trim());
        
        return new BasicFood.Builder()
            .identifier(identifier)
            .keywords(keywords)
            .caloriesPerServing(calories)
            .build();
    }

    private void loadCompositeFoods() {
        try (BufferedReader reader = new BufferedReader(new FileReader(COMPOSITE_FOODS_FILE))) {
            compositeFoods = reader.lines()
                .filter(line -> !line.trim().isEmpty() && !line.startsWith("#"))
                .map(this::parseCompositeFood)
                .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Error loading composite foods: " + e.getMessage());
        }
    }

    // private CompositeFood parseCompositeFood(String line) {
    //     String[] parts = line.split(",");
    //     String identifier = parts[0].trim();
    //     List<String> keywords = Arrays.asList(parts[1].trim().split(";"));
        
    //     CompositeFood.Builder builder = new CompositeFood.Builder()
    //         .identifier(identifier)
    //         .keywords(keywords);
        
    //     // Parse food components (assuming format: foodId:servings)
    //     for (int i = 2; i < parts.length; i++) {
    //         String[] componentParts = parts[i].split(":");
    //         String foodId = componentParts[0].trim();
    //         double servings = Double.parseDouble(componentParts[1].trim());
            
    //         // Find corresponding food
    //         Food componentFood = findFoodById(foodId);
    //         if (componentFood != null) {
    //             builder.addComponent(componentFood, servings);
    //         }
    //     }
        
    //     return builder.build();
    // }

    private CompositeFood parseCompositeFood(String line) {
    String[] parts = line.split(",");
    String identifier = parts[0].trim();
    List<String> keywords = Arrays.asList(parts[1].trim().split(";"));

    CompositeFood.Builder builder = new CompositeFood.Builder()
            .identifier(identifier)
            .keywords(keywords);

    // Parse food components (assuming format: foodId:servings)
    for (int i = 2; i < parts.length; i++) {
        if (!parts[i].contains(":")) {
            System.err.println("Warning: Skipping invalid component format: " + parts[i]);
            continue;
        }
        String[] componentParts = parts[i].split(":");
        if (componentParts.length < 2) {
            System.err.println("Warning: Incomplete component info: " + parts[i]);
            continue;
        }
        String foodId = componentParts[0].trim();
        double servings;
        try {
            servings = Double.parseDouble(componentParts[1].trim());
        } catch (NumberFormatException e) {
            System.err.println("Warning: Invalid servings value in: " + parts[i]);
            continue;
        }
        // Find corresponding food
        Food componentFood = findFoodById(foodId);
        if (componentFood != null) {
            builder.addComponent(componentFood, servings);
        }
    }
    
    return builder.build();
}


    private void loadDailyLogs() {
        try (BufferedReader reader = new BufferedReader(new FileReader(DAILY_LOGS_FILE))) {
            dailyLogs = reader.lines()
                .filter(line -> !line.trim().isEmpty() && !line.startsWith("#"))
                .map(this::parseDailyLog)
                .collect(Collectors.toMap(
                    DailyLog::getDate, 
                    log -> log, 
                    (existing, replacement) -> existing
                ));
        } catch (IOException e) {
            System.err.println("Error loading daily logs: " + e.getMessage());
        }
    }

    private DailyLog parseDailyLog(String line) {
        String[] parts = line.split(",");
        LocalDate date = LocalDate.parse(parts[0].trim());
        DailyLog dailyLog = new DailyLog(date);
        
        // Parse log entries
        for (int i = 1; i < parts.length; i++) {
            String[] entryParts = parts[i].split(":");
            String foodId = entryParts[0].trim();
            double servings = Double.parseDouble(entryParts[1].trim());
            
            Food food = findFoodById(foodId);
            if (food != null) {
                dailyLog.addFood(food, servings);
            }
        }
        
        return dailyLog;
    }

    public void saveDatabase() {
        saveBasicFoods();
        saveCompositeFoods();
        saveDailyLogs();
    }

    private void saveBasicFoods() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BASIC_FOODS_FILE))) {
            for (BasicFood food : basicFoods) {
                writer.println(String.format("%s,%s,%.2f", 
                    food.getIdentifier(), 
                    String.join(";", food.getKeywords()), 
                    food.getCaloriesPerServing()));
            }
        } catch (IOException e) {
            System.err.println("Error saving basic foods: " + e.getMessage());
        }
    }

    private void saveCompositeFoods() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(COMPOSITE_FOODS_FILE))) {
            for (CompositeFood food : compositeFoods) {
                StringBuilder sb = new StringBuilder();
                sb.append(food.getIdentifier()).append(",")
                  .append(String.join(";", food.getKeywords()));
                
                for (CompositeFood.FoodComponent component : food.getComponents()) {
                    sb.append(",")
                      .append(component.getFood().getIdentifier())
                      .append(":")
                      .append(component.getServings());
                }
                
                writer.println(sb.toString());
            }
        } catch (IOException e) {
            System.err.println("Error saving composite foods: " + e.getMessage());
        }
    }

    private void saveDailyLogs() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DAILY_LOGS_FILE))) {
            for (DailyLog log : dailyLogs.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append(log.getDate());
                
                for (DailyLog.LogEntry entry : log.getEntries()) {
                    sb.append(",")
                      .append(entry.getFood().getIdentifier())
                      .append(":")
                      .append(entry.getServings());
                }
                
                writer.println(sb.toString());
            }
        } catch (IOException e) {
            System.err.println("Error saving daily logs: " + e.getMessage());
        }
    }

    // Utility methods
    public Food findFoodById(String identifier) {
        // Search basic foods first
        Optional<BasicFood> basicFood = basicFoods.stream()
            .filter(f -> f.getIdentifier().equals(identifier))
            .findFirst();
        if (basicFood.isPresent()) return basicFood.get();

        // Then search composite foods
        Optional<CompositeFood> compositeFood = compositeFoods.stream()
            .filter(f -> f.getIdentifier().equals(identifier))
            .findFirst();
        return compositeFood.orElse(null);
    }

    // Methods to add, remove, and manage foods
    public void addBasicFood(BasicFood food) {
        basicFoods.add(food);
    }

    public void addCompositeFood(CompositeFood food) {
        compositeFoods.add(food);
    }

    public void addDailyLog(DailyLog log) {
        dailyLogs.put(log.getDate(), log);
    }

    public DailyLog getDailyLog(LocalDate date) {
        return dailyLogs.computeIfAbsent(date, DailyLog::new);
    }

    public List<BasicFood> getBasicFoods() {
        return new ArrayList<>(basicFoods);
    }

    public List<CompositeFood> getCompositeFoods() {
        return new ArrayList<>(compositeFoods);
    }
}