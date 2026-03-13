package com.mobile.config;

import com.mobile.constants.FrameworkConstants;
import com.mobile.enums.Platform;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Thread-safe singleton configuration reader.
 * Loads global config + platform-specific overrides.
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static ConfigReader instance;
    private final Properties properties = new Properties();

    private ConfigReader() {
        loadProperties(FrameworkConstants.GLOBAL_CONFIG);
    }

    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    public void loadPlatformConfig(Platform platform) {
        String configFile = platform == Platform.ANDROID
                ? FrameworkConstants.ANDROID_CONFIG
                : FrameworkConstants.IOS_CONFIG;
        loadProperties(configFile);
        log.info("Loaded platform config for: {}", platform);
    }

    private void loadProperties(String filePath) {
        try (FileInputStream fis = new FileInputStream(filePath)) {
            properties.load(fis);
            log.debug("Loaded properties from: {}", filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config file: " + filePath, e);
        }
    }

    public String get(String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null) {
            throw new RuntimeException("Property '" + key + "' not found in config files.");
        }
        return value.trim();
    }

    public String get(String key, String defaultValue) {
        return System.getProperty(key, properties.getProperty(key, defaultValue)).trim();
    }

    public int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public Platform getPlatform() {
        return Platform.fromString(get("platform"));
    }

    public String getAppiumServerUrl() {
        return get("appium.server.url", FrameworkConstants.APPIUM_SERVER_URL);
    }

    public String getDeviceName() {
        return get("device.name");
    }

    public String getPlatformVersion() {
        return get("platform.version");
    }

    public String getAppPath() {
        return get("app.path");
    }

    public String getBundleId() {
        return get("bundle.id", "");
    }

    public String getAppPackage() {
        return get("app.package", "");
    }

    public String getAppActivity() {
        return get("app.activity", "");
    }

    public int getImplicitWait() {
        return Integer.parseInt(get("implicit.wait", "10"));
    }

    public int getExplicitWait() {
        return Integer.parseInt(get("explicit.wait", "30"));
    }

    public int getNewCommandTimeout() {
        return Integer.parseInt(get("appium.command.timeout", "120"));
    }

    public int getWdaLaunchTimeout() {
        return Integer.parseInt(get("wda.launch.timeout", "60000"));
    }

    public int getWdaConnectionTimeout() {
        return Integer.parseInt(get("wda.connection.timeout", "60000"));
    }
}
