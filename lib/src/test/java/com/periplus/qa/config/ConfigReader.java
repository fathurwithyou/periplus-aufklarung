package com.periplus.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

/**
 * Singleton wrapper around <code>config.properties</code>.
 * System properties (<code>-Dperiplus.x=…</code>) always take precedence so
 * credentials never need to be committed.
 */
public final class ConfigReader {

    private static final String RESOURCE = "config.properties";
    private static final ConfigReader INSTANCE = new ConfigReader();

    private final Properties props = new Properties();

    private ConfigReader() {
        try (InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException(RESOURCE + " not found on test classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load " + RESOURCE, e);
        }
    }

    public static ConfigReader get() {
        return INSTANCE;
    }

    public String baseUrl() {
        return require("periplus.baseUrl");
    }

    public String loginUrl() {
        return baseUrl() + require("periplus.loginPath");
    }

    public String cartUrl() {
        return baseUrl() + require("periplus.cartPath");
    }

    public String email() {
        return require("periplus.email");
    }

    public String password() {
        return require("periplus.password");
    }

    public String searchKeyword() {
        return require("periplus.searchKeyword");
    }

    public String browser() {
        return getOrDefault("periplus.browser", "chrome");
    }

    public boolean headless() {
        return Boolean.parseBoolean(getOrDefault("periplus.headless", "false"));
    }

    public Duration explicitWait() {
        return Duration.ofSeconds(Long.parseLong(getOrDefault("periplus.explicitWaitSeconds", "20")));
    }

    public Duration pageLoadTimeout() {
        return Duration.ofSeconds(Long.parseLong(getOrDefault("periplus.pageLoadTimeoutSeconds", "45")));
    }

    private String require(String key) {
        String value = resolve(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required configuration '" + key + "' is missing. "
                            + "Set it in config.properties or pass -D" + key + "=… / -P" + key + "=…");
        }
        return value.trim();
    }

    private String getOrDefault(String key, String fallback) {
        String value = resolve(key);
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    private String resolve(String key) {
        String sys = System.getProperty(key);
        return (sys != null && !sys.isBlank()) ? sys : props.getProperty(key);
    }
}
