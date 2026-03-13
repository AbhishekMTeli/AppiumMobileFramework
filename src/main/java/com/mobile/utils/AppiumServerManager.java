package com.mobile.utils;

import com.mobile.config.ConfigReader;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.net.URL;
import java.time.Duration;

/**
 * Manages Appium server lifecycle (start/stop) programmatically.
 * Use when you want the framework to manage the server automatically.
 */
public final class AppiumServerManager {

    private static final Logger log = LogManager.getLogger(AppiumServerManager.class);
    private static AppiumDriverLocalService service;

    private AppiumServerManager() {}

    public static void startServer() {
        if (service != null && service.isRunning()) {
            log.info("Appium server is already running at: {}", service.getUrl());
            return;
        }

        String appiumJs = ConfigReader.getInstance().get("appium.js.path",
                System.getProperty("user.home") + "/.nvm/versions/node/default/bin/appium");

        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .usingDriverExecutable(new File(appiumJs))
                .usingPort(4723)
                .withArgument(GeneralServerFlag.LOG_LEVEL, "error")
                .withTimeout(Duration.ofSeconds(60));

        service = AppiumDriverLocalService.buildService(builder);
        service.start();

        if (service.isRunning()) {
            log.info("Appium server started at: {}", service.getUrl());
        } else {
            throw new RuntimeException("Failed to start Appium server");
        }
    }

    public static void stopServer() {
        if (service != null && service.isRunning()) {
            service.stop();
            log.info("Appium server stopped");
        }
    }

    public static boolean isRunning() {
        return service != null && service.isRunning();
    }

    public static URL getServiceUrl() {
        if (service == null) {
            throw new IllegalStateException("Appium server is not started");
        }
        return service.getUrl();
    }
}
