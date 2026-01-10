package com.companyname.omnitest.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Utility class to read configuration properties from config files
 */
public class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;
    private static final String DEFAULT_CONFIG_FILE = "src/test/resources/config/config.properties";

    static {
        loadProperties();
    }

    /**
     * Loads properties from the default config file
     */
    private static void loadProperties() {
        loadProperties(DEFAULT_CONFIG_FILE);
    }

    /**
     * Loads properties from a specific config file
     * 
     * @param configFilePath Path to the config file
     */
    public static void loadProperties(String configFilePath) {
        properties = new Properties();

        try (FileInputStream fileInputStream = new FileInputStream(configFilePath)) {
            properties.load(fileInputStream);
            logger.info("Successfully loaded properties from: {}", configFilePath);
        } catch (IOException e) {
            logger.error("Failed to load properties from: {}", configFilePath, e);
            // Create empty properties object to prevent null pointer exceptions
            properties = new Properties();
        }
    }

    /**
     * Gets a property value by key
     * 
     * @param key Property key
     * @return Property value or null if not found
     */
    public static String getProperty(String key) {
        // Check system property first (allows command line override)
        String value = System.getProperty(key);

        if (value == null) {
            if (properties == null) {
                loadProperties();
            }
            value = properties.getProperty(key);
        }

        if (value != null) {
            // Trim whitespace and resolve system properties
            value = value.trim();
            value = resolveSystemProperties(value);
        }

        return value;
    }

    /**
     * Gets a property value by key with a default value
     * 
     * @param key          Property key
     * @param defaultValue Default value if property is not found
     * @return Property value or default value
     */
    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * Gets a property value as integer
     * 
     * @param key          Property key
     * @param defaultValue Default value if property is not found or invalid
     * @return Property value as integer
     */
    public static int getIntProperty(String key, int defaultValue) {
        try {
            String value = getProperty(key);
            return (value != null) ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for property '{}', using default: {}", key, defaultValue);
            return defaultValue;
        }
    }

    /**
     * Gets a property value as boolean
     * 
     * @param key          Property key
     * @param defaultValue Default value if property is not found
     * @return Property value as boolean
     */
    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            return Boolean.parseBoolean(value);
        }
        return defaultValue;
    }

    /**
     * Gets a property value as double
     * 
     * @param key          Property key
     * @param defaultValue Default value if property is not found or invalid
     * @return Property value as double
     */
    public static double getDoubleProperty(String key, double defaultValue) {
        try {
            String value = getProperty(key);
            return (value != null) ? Double.parseDouble(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid double value for property '{}', using default: {}", key, defaultValue);
            return defaultValue;
        }
    }

    /**
     * Checks if a property exists
     * 
     * @param key Property key
     * @return true if property exists, false otherwise
     */
    public static boolean hasProperty(String key) {
        if (properties == null) {
            loadProperties();
        }
        return properties.containsKey(key);
    }

    /**
     * Gets all property keys
     * 
     * @return Set of all property keys
     */
    public static java.util.Set<String> getAllKeys() {
        if (properties == null) {
            loadProperties();
        }
        return properties.stringPropertyNames();
    }

    /**
     * Resolves system properties in the value (e.g., ${user.home})
     * 
     * @param value Property value that may contain system property references
     * @return Resolved value
     */
    private static String resolveSystemProperties(String value) {
        if (value == null || !value.contains("${")) {
            return value;
        }

        try {
            // Simple resolution for ${property.name} format
            while (value.contains("${")) {
                int start = value.indexOf("${");
                int end = value.indexOf("}", start);

                if (end == -1)
                    break;

                String propertyKey = value.substring(start + 2, end);
                String propertyValue = System.getProperty(propertyKey, "");

                value = value.substring(0, start) + propertyValue + value.substring(end + 1);
            }
        } catch (Exception e) {
            logger.warn("Error resolving system properties in value: {}", value, e);
        }

        return value;
    }

    /**
     * Gets environment-specific property
     * Environment can be specified via 'environment' property or ENVIRONMENT system
     * property
     * 
     * @param key Base property key
     * @return Environment-specific property value or base property value
     */
    public static String getEnvironmentProperty(String key) {
        String environment = getProperty("environment", System.getProperty("ENVIRONMENT", "dev"));

        // Try environment-specific property first
        String envKey = key + "." + environment;
        String value = getProperty(envKey);

        if (value != null) {
            logger.debug("Using environment-specific property: {} = {}", envKey, value);
            return value;
        }

        // Fall back to base property
        return getProperty(key);
    }

    /**
     * Reloads properties from the config file
     */
    public static void reloadProperties() {
        logger.info("Reloading properties from config file");
        loadProperties();
    }

    /**
     * Gets a formatted string with property values
     * 
     * @param template Template string with placeholders like {property.key}
     * @return Formatted string with property values substituted
     */
    public static String getFormattedProperty(String template) {
        if (template == null || !template.contains("{")) {
            return template;
        }

        String result = template;
        try {
            while (result.contains("{")) {
                int start = result.indexOf("{");
                int end = result.indexOf("}", start);

                if (end == -1)
                    break;

                String propertyKey = result.substring(start + 1, end);
                String propertyValue = getProperty(propertyKey, "");

                result = result.substring(0, start) + propertyValue + result.substring(end + 1);
            }
        } catch (Exception e) {
            logger.warn("Error formatting property template: {}", template, e);
        }

        return result;
    }
}