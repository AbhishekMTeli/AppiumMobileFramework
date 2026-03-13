package com.mobile.base;

import com.mobile.config.DriverManager;
import com.mobile.enums.WaitStrategy;
import com.mobile.utils.GestureUtils;
import com.mobile.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.time.Duration;
import java.util.List;

/**
 * Base page class providing common mobile interaction methods.
 * All Page Object classes extend this class.
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(this.getClass());

    protected BasePage() {
        PageFactory.initElements(
                new AppiumFieldDecorator(DriverManager.getDriver(), Duration.ofSeconds(10)),
                this
        );
    }

    protected AppiumDriver getDriver() {
        return DriverManager.getDriver();
    }

    // ===================== Element Actions =====================

    protected void click(WebElement element) {
        click(element, WaitStrategy.CLICKABLE);
    }

    protected void click(WebElement element, WaitStrategy waitStrategy) {
        waitFor(element, waitStrategy);
        element.click();
        log.debug("Clicked on element");
    }

    protected void click(By locator) {
        WaitUtils.waitForClickability(locator).click();
        log.debug("Clicked on locator: {}", locator);
    }

    protected void sendKeys(WebElement element, String text) {
        sendKeys(element, text, WaitStrategy.VISIBLE);
    }

    protected void sendKeys(WebElement element, String text, WaitStrategy waitStrategy) {
        waitFor(element, waitStrategy);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element", text);
    }

    protected String getText(WebElement element) {
        waitFor(element, WaitStrategy.VISIBLE);
        return element.getText();
    }

    protected String getAttribute(WebElement element, String attribute) {
        waitFor(element, WaitStrategy.PRESENCE);
        return element.getAttribute(attribute);
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isEnabled(WebElement element) {
        try {
            return element.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isSelected(WebElement element) {
        try {
            return element.isSelected();
        } catch (Exception e) {
            return false;
        }
    }

    protected List<WebElement> findElements(By locator) {
        return getDriver().findElements(locator);
    }

    protected WebElement findElement(By locator) {
        return getDriver().findElement(locator);
    }

    // ===================== Wait Methods =====================

    protected WebElement waitFor(WebElement element, WaitStrategy strategy) {
        if (strategy == WaitStrategy.CLICKABLE) {
            return WaitUtils.waitForClickability(element);
        } else if (strategy == WaitStrategy.VISIBLE) {
            return WaitUtils.waitForVisibility(element);
        }
        return element; // PRESENCE, NONE
    }

    protected void waitForVisibility(WebElement element) {
        WaitUtils.waitForVisibility(element);
    }

    protected void waitForInvisibility(WebElement element) {
        WaitUtils.waitForInvisibility(element);
    }

    // ===================== Gesture Methods =====================

    protected void swipeUp() {
        GestureUtils.swipeUp(0.5);
    }

    protected void swipeDown() {
        GestureUtils.swipeDown(0.5);
    }

    protected void swipeLeft() {
        GestureUtils.swipeLeft();
    }

    protected void swipeRight() {
        GestureUtils.swipeRight();
    }

    protected void scrollToText(String text) {
        GestureUtils.scrollToElement(text);
    }

    protected void longPress(WebElement element) {
        GestureUtils.longPress(element, 2000);
    }

    protected void hideKeyboard() {
        GestureUtils.hideKeyboard();
    }

    // ===================== Verification Helpers =====================

    protected boolean isElementPresent(By locator) {
        return !getDriver().findElements(locator).isEmpty();
    }

    protected boolean waitAndCheckVisibility(WebElement element) {
        try {
            WaitUtils.waitForVisibility(element);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
