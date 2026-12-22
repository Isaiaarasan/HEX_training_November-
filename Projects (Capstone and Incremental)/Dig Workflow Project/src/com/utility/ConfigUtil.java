package com.utility;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads application and database configuration from environment variables or config.properties.
 * Avoids hardcoding credentials or business rates in source code.
 */
public class ConfigUtil {
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        } catch (IOException ignored) {
            // Environment variables or system properties may still supply values
        }
        return props;
    }

    public static String get(String key, String envKey) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String propVal = PROPERTIES.getProperty(key);
        if (propVal != null) {
            return propVal.trim();
        }
        throw new IllegalStateException("Missing configuration key: " + key + " (or env " + envKey + ")");
    }

    public static double getDouble(String key, String envKey) {
        String raw = get(key, envKey);
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid numeric value for " + key + ": " + raw);
        }
    }
}
