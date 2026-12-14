package com.framework.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Properties properties = loadProperties();

    private static Properties loadProperties() {
        Properties config = new Properties();
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input != null) {
                config.load(input);
            }
        } catch (IOException exception) {
            throw new RuntimeException("Unable to load config.properties", exception);
        }
        return config;
    }

    public static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }

        String value = properties.getProperty(key);
        if (value != null && value.matches("\\$\\{[^}]+\\}")) {
            String environmentKey = value.substring(2, value.length() - 1);
            String environmentValue = System.getenv(environmentKey);
            if (environmentValue != null && !environmentValue.isBlank()) {
                return environmentValue;
            }
        }

        return value;
    }

    public static String getRequired(String key) {
        String value = get(key);
        if (value == null || value.isBlank() || value.matches("\\$\\{[^}]+\\}")) {
            throw new IllegalStateException("Required configuration is missing: " + key);
        }
        return value;
    }
}