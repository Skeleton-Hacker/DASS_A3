package com.yada.database;

import com.yada.model.BasicFood;
import com.yada.model.CompositeFood;
import com.yada.model.DailyLog;
import com.yada.model.Food;
import com.yada.model.DietGoalProfile;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
// import java.util.stream.Collectors;

public class DatabaseManager {
    private static final String DATA_DIR = "data";
    private static final String BASIC_FOODS_FILE = DATA_DIR + "/basic_foods.csv";
    private static final String COMPOSITE_FOODS_FILE = DATA_DIR + "/composite_foods.csv";
    private static final String DAILY_LOGS_FILE = DATA_DIR + "/daily_logs.csv";
    private static final String USER_PROFILES_FILE = DATA_DIR + "/user_profiles.csv"; // New file

    public enum SearchMode {
        ANY,
        ALL
    }

    private List<BasicFood> basicFoods;
    private List<CompositeFood> compositeFoods;
    private Map<LocalDate, DailyLog> dailyLogs;
    private Map<LocalDate, DietGoalProfile> userProfiles = new HashMap<>();

    private static DatabaseManager instance;

    private DatabaseManager() {
        basicFoods = new ArrayList<>();
        compositeFoods = new ArrayList<>();
        dailyLogs = new HashMap<>();
        loadDatabase();
        // Load user profiles
        loadUserProfiles();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public boolean loadDatabase() {
        boolean success = true;

        try {
            File basicFoodsFile = new File(BASIC_FOODS_FILE);
            File compositeFoodsFile = new File(COMPOSITE_FOODS_FILE);
            File dailyLogsFile = new File(DAILY_LOGS_FILE);

            // Load basic foods
            if (basicFoodsFile.exists() && basicFoodsFile.length() > 0) {
                basicFoods.clear();
                loadBasicFoods();
            } else {
                basicFoods.clear();
            }

            // Load composite foods
            if (compositeFoodsFile.exists() && compositeFoodsFile.length() > 0) {
                compositeFoods.clear();
                loadCompositeFoods();
            } else {
                compositeFoods.clear();
            }

            // Load daily logs
            if (dailyLogsFile.exists() && dailyLogsFile.length() > 0) {
                dailyLogs.clear();
                loadDailyLogs();
            } else {
                dailyLogs.clear();
            }

        } catch (Exception e) {
            System.err.println("Error loading database: " + e.getMessage());
            success = false;
        }

        return success;
    }

    private void loadBasicFoods() {
        try (BufferedReader reader = new BufferedReader(new FileReader(BASIC_FOODS_FILE))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return; // Empty file
            }
            String line;
            while ((line = reader.readLine()) != null) {
                BasicFood food = parseBasicFood(line);
                basicFoods.add(food);
            }
        } catch (IOException e) {
            System.out.println("Basic foods file not found. Starting with empty database.");
        }
    }

    private BasicFood parseBasicFood(String line) {
        String[] parts = splitCsvLine(line);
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
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return; // Empty file
            }
            String line;
            while ((line = reader.readLine()) != null) {
                CompositeFood food = parseCompositeFood(line);
                if (food != null) {
                    compositeFoods.add(food);
                }
            }
        } catch (IOException e) {
            System.out.println("Composite foods file not found. Starting with empty database.");
        }
    }

    private CompositeFood parseCompositeFood(String line) {
        String[] parts = splitCsvLine(line);
        if (parts.length < 4) return null;

        String identifier = parts[0].trim();
        List<String> keywords = Arrays.asList(parts[1].trim().split(";"));
        CompositeFood.Builder builder = new CompositeFood.Builder()
                .identifier(identifier)
                .keywords(keywords);

        for (int i = 2; i < parts.length; i += 2) {
            String foodId = parts[i].trim();
            if (i + 1 >= parts.length) break;
            try {
                double servings = Double.parseDouble(parts[i + 1].trim());
                Food component = findFoodById(foodId);
                if (component != null) {
                    builder.addComponent(component, servings);
                } else {
                    System.err.println("Warning: Food with id '" + foodId +
                            "' not found when loading composite food '" + identifier + "'");
                }
            } catch (NumberFormatException e) {
                System.err.println("Warning: Invalid serving amount for food '" +
                        foodId + "' in composite food '" + identifier + "'");
            }
        }
        return builder.build();
    }

    private void loadDailyLogs() {
        try (BufferedReader reader = new BufferedReader(new FileReader(DAILY_LOGS_FILE))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return; // Empty file
            }
            String line;
            while ((line = reader.readLine()) != null) {
                parseDailyLog(line);
            }
        } catch (IOException e) {
            System.out.println("Daily logs file not found. Starting with empty database.");
        }
    }

    private void parseDailyLog(String line) {
        String[] parts = splitCsvLine(line);
        if (parts.length < 1) return;
        LocalDate date = LocalDate.parse(parts[0].trim());
        DailyLog log = new DailyLog(date);
        for (int i = 1; i < parts.length; i += 2) {
            String foodId = parts[i].trim();
            if (i + 1 >= parts.length) break;
            double servings = Double.parseDouble(parts[i + 1].trim());
            Food food = findFoodById(foodId);
            if (food != null) {
                log.addFood(food, servings);
            }
        }
        dailyLogs.put(date, log);
    }

    private String[] splitCsvLine(String line) {
        if (line == null || line.isEmpty()) {
            return new String[0];
        }
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(field.toString());
                field = new StringBuilder();
            } else {
                field.append(c);
            }
        }
        if (inQuotes) {
            System.err.println("Warning: Unbalanced quotes in CSV line: " + line);
        }
        result.add(field.toString());
        return result.toArray(new String[0]);
    }

    public void saveDatabase() {
        saveBasicFoods();
        saveCompositeFoods();
        saveDailyLogs();
        saveUserProfiles(); // New call
    }

    private void saveBasicFoods() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BASIC_FOODS_FILE))) {
            writer.println("identifier,keywords,calories_per_serving");
            for (BasicFood food : basicFoods) {
                String identifier = escapeField(food.getIdentifier());
                String keywords = escapeField(String.join(";", food.getKeywords()));
                writer.println(String.format("%s,%s,%.2f",
                        identifier, keywords, food.getCaloriesPerServing()));
            }
        } catch (IOException e) {
            System.err.println("Error saving basic foods: " + e.getMessage());
        }
    }

    private void saveCompositeFoods() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(COMPOSITE_FOODS_FILE))) {
            writer.println("identifier,keywords,component_entries");
            for (CompositeFood food : compositeFoods) {
                StringBuilder line = new StringBuilder();
                line.append(escapeField(food.getIdentifier())).append(",");
                line.append(escapeField(String.join(";", food.getKeywords())));
                for (CompositeFood.FoodComponent component : food.getComponents()) {
                    line.append(",").append(escapeField(component.getFood().getIdentifier()));
                    line.append(",").append(component.getServings());
                }
                writer.println(line);
            }
        } catch (IOException e) {
            System.err.println("Error saving composite foods: " + e.getMessage());
        }
    }

    private void saveDailyLogs() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DAILY_LOGS_FILE))) {
            writer.println("date,food_entries");
            for (Map.Entry<LocalDate, DailyLog> entry : dailyLogs.entrySet()) {
                DailyLog log = entry.getValue();
                StringBuilder line = new StringBuilder();
                line.append(log.getDate());
                for (DailyLog.LogEntry logEntry : log.getEntries()) {
                    line.append(",").append(escapeField(logEntry.getFood().getIdentifier()));
                    line.append(",").append(logEntry.getServings());
                }
                writer.println(line);
            }
        } catch (IOException e) {
            System.err.println("Error saving daily logs: " + e.getMessage());
        }
    }

    private void saveUserProfiles() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USER_PROFILES_FILE))) {
            // CSV header
            writer.println("date,gender,height,age,weight,activity");
            for (Map.Entry<LocalDate, DietGoalProfile> entry : userProfiles.entrySet()) {
                LocalDate date = entry.getKey();
                DietGoalProfile dp = entry.getValue();
                writer.println(String.format(
                    "%s,%s,%.2f,%d,%.2f,%s",
                    date.toString(),
                    dp.getGender().name(),
                    dp.getHeight(),
                    dp.getAge(),
                    dp.getWeight(),
                    dp.getActivityLevel().name()
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving user profile data: " + e.getMessage());
        }
    }

    private String escapeField(String field) {
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }

    private void loadUserProfiles() {
        File profileFile = new File(USER_PROFILES_FILE);
        if (!profileFile.exists() || profileFile.length() == 0) {
            return; // no profiles yet
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(profileFile))) {
            String header = reader.readLine(); // e.g. "date,gender,height,age,weight,activity"
            String line;
            while ((line = reader.readLine()) != null) {
                parseUserProfile(line);
            }
        } catch (IOException e) {
            System.err.println("Error loading user profile data: " + e.getMessage());
        }
    }

    private void parseUserProfile(String line) {
        String[] parts = splitCsvLine(line); 
        if (parts.length < 6) return;
        LocalDate date = LocalDate.parse(parts[0].trim());
        DietGoalProfile.Gender gender = DietGoalProfile.Gender.valueOf(parts[1].trim());
        double height = Double.parseDouble(parts[2].trim());
        int age = Integer.parseInt(parts[3].trim());
        double weight = Double.parseDouble(parts[4].trim());
        DietGoalProfile.ActivityLevel activity = DietGoalProfile.ActivityLevel.valueOf(parts[5].trim());

        DietGoalProfile profile = new DietGoalProfile
                .Builder()
                .gender(gender)
                .height(height)
                .age(age)
                .weight(weight)
                .activityLevel(activity)
                .build();
        userProfiles.put(date, profile);
    }

    public Food findFoodById(String identifier) {
        for (BasicFood food : basicFoods) {
            if (food.getIdentifier().equals(identifier)) {
                return food;
            }
        }
        for (CompositeFood food : compositeFoods) {
            if (food.getIdentifier().equals(identifier)) {
                return food;
            }
        }
        return null;
    }

    public void addBasicFood(BasicFood food) {
        if (findFoodById(food.getIdentifier()) != null) {
            System.err.println("Warning: Food with ID '" + food.getIdentifier() +
                    "' already exists. Not adding duplicate.");
            return;
        }
        basicFoods.add(food);
    }

    public void addCompositeFood(CompositeFood food) {
        if (findFoodById(food.getIdentifier()) != null) {
            System.err.println("Warning: Food with ID '" + food.getIdentifier() +
                    "' already exists. Not adding duplicate.");
            return;
        }
        compositeFoods.add(food);
    }

    public void addDailyLog(DailyLog log) {
        dailyLogs.put(log.getDate(), log);
    }

    public DailyLog getDailyLog(LocalDate date) {
        DailyLog log = dailyLogs.computeIfAbsent(date, DailyLog::new);
        // If no daily profile is set, try to seed it with the previous day's profile.
        if (log.getDailyProfile() == null) {
            LocalDate prevDate = date.minusDays(1);
            DailyLog prevLog = dailyLogs.get(prevDate);
            if (prevLog != null && prevLog.getDailyProfile() != null) {
                // Create a new profile for the current day using previous day's values.
                DietGoalProfile prevProfile = prevLog.getDailyProfile();
                DietGoalProfile newProfile = new DietGoalProfile.Builder()
                        .gender(prevProfile.getGender())
                        .height(prevProfile.getHeight())
                        .age(prevProfile.getAge())
                        .weight(prevProfile.getWeight())
                        .activityLevel(prevProfile.getActivityLevel())
                        .build();
                log.setDailyProfile(newProfile);
            }
        }
        return log;
    }

    public DailyLog getExistingDailyLog(LocalDate date) {
        return dailyLogs.get(date); // Returns null if absent
    }

    public List<BasicFood> getBasicFoods() {
        return new ArrayList<>(basicFoods);
    }

    public List<CompositeFood> getCompositeFoods() {
        return new ArrayList<>(compositeFoods);
    }

    public DietGoalProfile getProfileForDate(LocalDate date) {
        return userProfiles.get(date);
    }

    public void setProfileForDate(LocalDate date, DietGoalProfile profile) {
        userProfiles.put(date, profile);
    }

    /**
     * Allows searching for foods by a list of keywords, using ANY or ALL matching.
     */
    public List<Food> findFoodsByKeywords(List<String> keywords, SearchMode mode) {
        if (keywords == null || keywords.isEmpty()) {
            return new ArrayList<>();
        }

        List<Food> results = new ArrayList<>();

        // Combine all foods for searching
        List<Food> allFoods = new ArrayList<>();
        allFoods.addAll(basicFoods);
        allFoods.addAll(compositeFoods);

        for (Food food : allFoods) {
            boolean match = false;
            List<String> foodKeywords = food.getKeywords();

            if (mode == SearchMode.ALL) {
                // ALL mode: All keywords must be present
                match = foodKeywords.containsAll(keywords);
            } else if (mode == SearchMode.ANY) {
                // ANY mode: At least one keyword must match exactly
                for (String keyword : keywords) {
                    if (foodKeywords.contains(keyword)) {
                        match = true;
                        break;
                    }
                }
            }

            if (match) {
                results.add(food);
            }
        }

        return results;
    }
}