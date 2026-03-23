package com.ntu.meetup.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Thread-safe singleton that loads application.properties once at class-loading
 * time and exposes typed accessors to the rest of the application.
 *
 * <p>Classpath-based loading means the file must be present under
 * {@code src/main/resources/} so Maven includes it in the WAR's WEB-INF/classes.
 * If the file is absent, the application fails fast at startup rather than
 * silently using null values at runtime.</p>
 *
 * <p>Initialisation-on-demand: the JVM guarantees that the static initialiser
 * runs exactly once and is visible to all threads without explicit synchronisation,
 * giving us a lock-free singleton.</p>
 */
public final class PropertiesLoader {

    private static final Logger log = LoggerFactory.getLogger(PropertiesLoader.class);
    private static final String PROPERTIES_FILE = "/application.properties";

    /** Loaded once at class-initialisation time; never mutated thereafter. */
    private static final Properties APPLICATION_PROPERTIES = loadFromClasspath();

    private PropertiesLoader() {
        // Utility class — prevent instantiation
    }

    /**
     * Reads application.properties from the classpath.
     * Throws an {@link ExceptionInInitializerError} (which wraps the cause)
     * if the file cannot be found, so the Tomcat deployment fails visibly
     * rather than propagating NullPointerExceptions later.
     *
     * @return populated {@link Properties} instance
     */
    private static Properties loadFromClasspath() {
        Properties props = new Properties();
        try (InputStream stream = PropertiesLoader.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (stream == null) {
                throw new IllegalStateException(
                        "application.properties not found on classpath. " +
                        "Ensure the file exists under src/main/resources/.");
            }
            props.load(stream);
            log.info("application.properties loaded successfully ({} keys)", props.size());
        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    "Failed to read application.properties: " + e.getMessage());
        }
        return props;
    }

    /**
     * Returns the string value for the given key, or {@code null} if absent.
     *
     * @param key the property key, e.g. {@code "mongodb.uri"}
     * @return the associated value, or {@code null}
     */
    public static String get(String key) {
        return APPLICATION_PROPERTIES.getProperty(key);
    }

    /**
     * Returns the string value for the given key, falling back to
     * {@code defaultValue} if the key is absent or blank.
     *
     * @param key          the property key
     * @param defaultValue fallback value
     * @return property value or the provided default
     */
    public static String getOrDefault(String key, String defaultValue) {
        String value = APPLICATION_PROPERTIES.getProperty(key);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }

    /**
     * Returns the integer value for the given key.
     *
     * @param key          the property key
     * @param defaultValue fallback value used when the key is missing or unparseable
     * @return parsed integer or the provided default
     */
    public static int getInt(String key, int defaultValue) {
        String value = APPLICATION_PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            log.warn("Property '{}' has non-integer value '{}'; using default {}", key, value, defaultValue);
            return defaultValue;
        }
    }
}
