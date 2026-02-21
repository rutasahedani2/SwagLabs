package config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;


public class ConfigManager {

    private static final Logger log = LoggerFactory.getLogger(ConfigManager.class);
    private static final Properties properties = new Properties();

    static {
        loadProperties("config/config.properties");
    }

    private ConfigManager() {}

    private static void loadProperties(String filePath) {
        try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream(filePath)) {
            if (is != null) {
                properties.load(is);
                log.info("Loaded config from: {}", filePath);
            } else {
                log.warn("Config file not found: {}. Using system/env vars only.", filePath);
            }
        } catch (IOException e) {
            log.error("Error loading config file: {}", e.getMessage());
        }
    }


    public static String get(String key, String defaultValue) {
        // 1. System property (-Dkey=value)
        String value = System.getProperty(key);
        if (value != null && !value.isEmpty()) return value;

        // 2. Environment variable
        value = System.getenv(key);
        if (value != null && !value.isEmpty()) return value;

        // 3. Properties file
        value = properties.getProperty(key);
        if (value != null && !value.isEmpty()) return value;

        // 4. Default
        log.debug("Config key '{}' not found, using default: {}", key, defaultValue);
        return defaultValue;
    }

    public static String get(String key) {
        return get(key, null);
    }
}
