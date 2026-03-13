package com.mobile.factory;

import com.mobile.config.ConfigReader;
import com.mobile.enums.Platform;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Factory class responsible for creating platform-specific AppiumDriver instances.
 * Supports Android (UiAutomator2), iOS (XCUITest), mobile web, and BrowserStack cloud.
 */
public final class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);
    private static final String BROWSERSTACK_HUB = "https://hub-cloud.browserstack.com/wd/hub";

    private DriverFactory() {}

    public static AppiumDriver createDriver(Platform platform) {
        ConfigReader config = ConfigReader.getInstance();
        config.loadPlatformConfig(platform);

        boolean isCloud = Boolean.parseBoolean(System.getProperty("cloud", "false"));
        boolean isMobileWeb = Boolean.parseBoolean(config.get("mobile.web", "false"));

        if (isCloud) {
            return createBrowserStackDriver(platform, config, isMobileWeb);
        }

        URL serverUrl = getServerUrl(config.getAppiumServerUrl());
        if (platform == Platform.ANDROID) {
            return isMobileWeb
                    ? createAndroidWebDriver(serverUrl, config)
                    : createAndroidDriver(serverUrl, config);
        } else {
            return isMobileWeb
                    ? createIOSWebDriver(serverUrl, config)
                    : createIOSDriver(serverUrl, config);
        }
    }

    // ─── Native App Drivers ────────────────────────────────────────────────────

    private static AndroidDriver createAndroidDriver(URL serverUrl, ConfigReader config) {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setDeviceName(config.getDeviceName());
        options.setPlatformVersion(config.getPlatformVersion());
        options.setNewCommandTimeout(Duration.ofSeconds(config.getNewCommandTimeout()));
        options.setAutoGrantPermissions(true);
        options.setNoReset(false);
        options.setFullReset(false);

        String appPath = config.getAppPath();
        if (!appPath.isBlank()) {
            options.setApp(appPath);
        } else {
            options.setAppPackage(config.getAppPackage());
            options.setAppActivity(config.getAppActivity());
        }

        options.setCapability("appium:screenshotOnFailure", true);

        log.info("Creating AndroidDriver for device: {}", config.getDeviceName());
        AndroidDriver driver = new AndroidDriver(serverUrl, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        return driver;
    }

    private static IOSDriver createIOSDriver(URL serverUrl, ConfigReader config) {
        XCUITestOptions options = new XCUITestOptions();
        options.setDeviceName(config.getDeviceName());
        options.setPlatformVersion(config.getPlatformVersion());
        options.setNewCommandTimeout(Duration.ofSeconds(config.getNewCommandTimeout()));
        options.setAutoAcceptAlerts(true);
        options.setNoReset(false);

        String appPath = config.getAppPath();
        if (!appPath.isBlank()) {
            options.setApp(appPath);
        } else {
            options.setBundleId(config.getBundleId());
        }

        options.setCapability("appium:wdaLaunchTimeout", config.getWdaLaunchTimeout());
        options.setCapability("appium:wdaConnectionTimeout", config.getWdaConnectionTimeout());

        log.info("Creating IOSDriver for device: {}", config.getDeviceName());
        IOSDriver driver = new IOSDriver(serverUrl, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        return driver;
    }

    // ─── Mobile Web Drivers ────────────────────────────────────────────────────

    private static AndroidDriver createAndroidWebDriver(URL serverUrl, ConfigReader config) {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setDeviceName(config.getDeviceName());
        options.setPlatformVersion(config.getPlatformVersion());
        options.setNewCommandTimeout(Duration.ofSeconds(config.getNewCommandTimeout()));
        options.setCapability("browserName", config.get("browser.name", "Chrome"));

        log.info("Creating Android Web Driver (browser: {}) for device: {}",
                config.get("browser.name", "Chrome"), config.getDeviceName());
        AndroidDriver driver = new AndroidDriver(serverUrl, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        return driver;
    }

    private static IOSDriver createIOSWebDriver(URL serverUrl, ConfigReader config) {
        XCUITestOptions options = new XCUITestOptions();
        options.setDeviceName(config.getDeviceName());
        options.setPlatformVersion(config.getPlatformVersion());
        options.setNewCommandTimeout(Duration.ofSeconds(config.getNewCommandTimeout()));
        options.setCapability("browserName", config.get("browser.name", "Safari"));

        log.info("Creating iOS Web Driver (browser: {}) for device: {}",
                config.get("browser.name", "Safari"), config.getDeviceName());
        IOSDriver driver = new IOSDriver(serverUrl, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        return driver;
    }

    // ─── BrowserStack Cloud Driver ─────────────────────────────────────────────

    private static AppiumDriver createBrowserStackDriver(Platform platform, ConfigReader config, boolean isMobileWeb) {
        String bsUsername = System.getenv("BROWSERSTACK_USERNAME");
        String bsAccessKey = System.getenv("BROWSERSTACK_ACCESS_KEY");

        if (bsUsername == null || bsAccessKey == null) {
            throw new RuntimeException(
                    "BrowserStack credentials not set. Export BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY.");
        }

        MutableCapabilities bsOptions = new MutableCapabilities();
        bsOptions.setCapability("userName", bsUsername);
        bsOptions.setCapability("accessKey", bsAccessKey);
        bsOptions.setCapability("projectName", config.get("bs.project", "Mobile Automation"));
        bsOptions.setCapability("buildName", config.get("bs.build", "Build-" + System.currentTimeMillis()));
        bsOptions.setCapability("sessionName", config.get("bs.session", "Test Session"));
        bsOptions.setCapability("networkLogs", true);
        bsOptions.setCapability("deviceLogs", true);
        bsOptions.setCapability("video", true);

        URL hubUrl = getServerUrl(BROWSERSTACK_HUB);

        if (platform == Platform.ANDROID) {
            UiAutomator2Options options = new UiAutomator2Options();
            options.setDeviceName(config.get("bs.device", "Samsung Galaxy S23"));
            options.setPlatformVersion(config.get("bs.os.version", "13.0"));
            if (isMobileWeb) {
                options.setCapability("browserName", config.get("browser.name", "Chrome"));
            } else {
                options.setApp(config.get("bs.app.url", ""));
            }
            options.setCapability("bstack:options", bsOptions);
            log.info("Creating BrowserStack AndroidDriver");
            return new AndroidDriver(hubUrl, options);
        } else {
            XCUITestOptions options = new XCUITestOptions();
            options.setDeviceName(config.get("bs.device", "iPhone 14"));
            options.setPlatformVersion(config.get("bs.os.version", "16"));
            if (isMobileWeb) {
                options.setCapability("browserName", config.get("browser.name", "Safari"));
            } else {
                options.setApp(config.get("bs.app.url", ""));
            }
            options.setCapability("bstack:options", bsOptions);
            log.info("Creating BrowserStack IOSDriver");
            return new IOSDriver(hubUrl, options);
        }
    }

    // ─── Utility ───────────────────────────────────────────────────────────────

    private static URL getServerUrl(String url) {
        try {
            return new URL(url);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL: " + url, e);
        }
    }
}
