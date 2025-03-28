package com.yada.service;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Central configuration for API keys and settings
 */
public class ApiConfiguration {
    private static final Properties properties = new Properties();
    private static final String CONFIG_FILE = "config/api_keys.properties";
    
    static {
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            properties.load(in);
        } catch (IOException e) {
            System.err.println("Warning: Could not load API configuration: " + e.getMessage());
        }
    }
    
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
    
    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}