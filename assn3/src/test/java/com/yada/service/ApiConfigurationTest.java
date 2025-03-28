package com.yada.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ApiConfigurationTest {

    @Test
    public void testGetProperty() {
        // Test with property that should exist
        String apiKey = ApiConfiguration.getProperty("usda.api.key");
        // We don't check the value, just that it returns something
        assertNotNull(apiKey, "USDA API key should be configured");
    }
    
    @Test
    public void testGetPropertyWithDefault() {
        // Test with non-existent property
        String nonExistent = ApiConfiguration.getProperty("non.existent.key", "default");
        assertEquals("default", nonExistent, "Should return default value for non-existent key");
    }
}