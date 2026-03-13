package com.mobile.utils;

import com.mobile.config.DriverManager;
import com.mobile.constants.FrameworkConstants;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Centralized wait utilities for explicit, fluent, and polling waits.
 */
public final class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);

    private WaitUtils() {}

    private static WebDriverWait getWait(int timeoutSeconds) {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeoutSeconds));
    }

    private static WebDriverWait getWait() {
        return getWait(FrameworkConstants.EXPLICIT_WAIT);
    }

    public static WebElement waitForVisibility(WebElement element) {
        log.debug("Waiting for element visibility");
        return getWait().until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement waitForVisibility(By locator) {
        log.debug("Waiting for element visibility by locator: {}", locator);
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickability(WebElement element) {
        log.debug("Waiting for element clickability");
        return getWait().until(ExpectedConditions.elementToBeClickable(element));
    }

    public static WebElement waitForClickability(By locator) {
        log.debug("Waiting for element clickability by locator: {}", locator);
        return getWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean waitForInvisibility(WebElement element) {
        log.debug("Waiting for element invisibility");
        return getWait().until(ExpectedConditions.invisibilityOf(element));
    }

    public static boolean waitForInvisibility(By locator) {
        return getWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static WebElement waitForPresence(By locator) {
        log.debug("Waiting for element presence by locator: {}", locator);
        return getWait().until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static boolean waitForTextToBePresentInElement(WebElement element, String text) {
        return getWait().until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    public static WebElement fluentWait(By locator, int timeoutSeconds, int pollingMillis) {
        AppiumDriver driver = DriverManager.getDriver();
        FluentWait<AppiumDriver> wait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(pollingMillis))
                .ignoring(NoSuchElementException.class);
        return wait.until(d -> d.findElement(locator));
    }

    /**
     * Pauses execution using a fluent wait polling a no-op condition.
     * Avoids Thread.sleep — respects driver context and is interruptible cleanly.
     * Use sparingly; prefer explicit waits for element conditions.
     */
    public static void pause(int seconds) {
        log.warn("pause({}) called — prefer explicit waits over fixed delays", seconds);
        AppiumDriver driver = DriverManager.getDriver();
        new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(seconds))
                .pollingEvery(Duration.ofSeconds(seconds))
                .ignoring(Exception.class)
                .until(d -> false); // always times out after the full duration
    }
}
