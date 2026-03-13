package com.mobile.base;

import com.mobile.config.ConfigReader;
import com.mobile.config.DriverManager;
import com.mobile.constants.FrameworkConstants;
import com.mobile.enums.Platform;
import com.mobile.factory.DriverFactory;
import com.mobile.utils.ScreenshotUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.screenrecording.CanRecordScreen;
import io.qameta.allure.Allure;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.Base64;

/**
 * Base test class providing driver lifecycle management and cross-cutting concerns.
 * All test classes extend this class.
 *
 * Lifecycle:
 *   @BeforeSuite   → Suite-level setup (e.g., start Appium server)
 *   @BeforeClass   → Class-level setup
 *   @BeforeMethod  → Initialize driver per test (supports parallel)
 *   @AfterMethod   → Quit driver, capture screenshot on failure
 *   @AfterClass    → Class-level teardown
 *   @AfterSuite    → Suite-level teardown (e.g., stop Appium server, generate reports)
 */
public abstract class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        log.info("============================================================");
        log.info("  STARTING TEST SUITE");
        log.info("  Platform: {}", ConfigReader.getInstance().get("platform", "ANDROID"));
        log.info("============================================================");
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"platform"})
    public void setUp(@Optional("ANDROID") String platformParam) {
        Platform platform = Platform.fromString(
                System.getProperty("platform", platformParam)
        );
        log.info("Setting up driver for platform: {} | Thread: {}", platform, Thread.currentThread().getName());

        AppiumDriver driver = DriverFactory.createDriver(platform);
        DriverManager.setDriver(driver);
        startScreenRecording(driver);

        log.info("Driver initialized successfully");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("Test FAILED: {}", result.getName());
            captureFailureScreenshot(result.getName());
            saveVideoRecording(result.getName());
        } else {
            stopScreenRecording(); // discard on pass/skip
            if (result.getStatus() == ITestResult.SUCCESS) {
                log.info("Test PASSED: {}", result.getName());
            } else {
                log.warn("Test SKIPPED: {}", result.getName());
            }
        }

        DriverManager.removeDriver();
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTearDown() {
        log.info("============================================================");
        log.info("  TEST SUITE COMPLETED");
        log.info("============================================================");
    }

    private void startScreenRecording(AppiumDriver driver) {
        try {
            if (driver instanceof CanRecordScreen) {
                ((CanRecordScreen) driver).startRecordingScreen();
                log.debug("Screen recording started");
            }
        } catch (Exception e) {
            log.warn("Screen recording not supported on this device: {}", e.getMessage());
        }
    }

    private void stopScreenRecording() {
        try {
            AppiumDriver driver = DriverManager.getDriver();
            if (driver instanceof CanRecordScreen) {
                ((CanRecordScreen) driver).stopRecordingScreen();
            }
        } catch (Exception e) {
            log.warn("Failed to stop screen recording: {}", e.getMessage());
        }
    }

    private void saveVideoRecording(String testName) {
        try {
            AppiumDriver driver = DriverManager.getDriver();
            if (driver instanceof CanRecordScreen) {
                String base64Video = ((CanRecordScreen) driver).stopRecordingScreen();
                if (base64Video != null && !base64Video.isEmpty()) {
                    byte[] videoBytes = Base64.getDecoder().decode(base64Video);
                    // Save to disk
                    new File(FrameworkConstants.VIDEOS_PATH).mkdirs();
                    File videoFile = new File(FrameworkConstants.VIDEOS_PATH + File.separator + "FAIL_" + testName + ".mp4");
                    FileUtils.writeByteArrayToFile(videoFile, videoBytes);
                    // Attach to Allure
                    Allure.addAttachment("Failure Video - " + testName, "video/mp4",
                            new ByteArrayInputStream(videoBytes), "mp4");
                    log.info("Video recording saved: {}", videoFile.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            log.warn("Failed to save video recording: {}", e.getMessage());
        }
    }

    private void captureFailureScreenshot(String testName) {
        try {
            byte[] screenshotBytes = ScreenshotUtils.captureScreenshotAsBytes();
            if (screenshotBytes.length > 0) {
                // Attach to Allure report
                Allure.addAttachment("Failure Screenshot - " + testName,
                        "image/png", new ByteArrayInputStream(screenshotBytes), "png");
                log.info("Screenshot attached to Allure report for: {}", testName);
            }
            // Also save to disk
            ScreenshotUtils.captureScreenshot("FAIL_" + testName);
        } catch (Exception e) {
            log.warn("Failed to capture screenshot on failure: {}", e.getMessage());
        }
    }
}
