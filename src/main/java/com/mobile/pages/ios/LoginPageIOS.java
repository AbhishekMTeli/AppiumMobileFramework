package com.mobile.pages.ios;

import com.mobile.base.BasePage;
import com.mobile.pages.common.ILoginPage;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

/**
 * iOS-specific Login Page Object.
 * Uses XCUITest locator strategies.
 */
public class LoginPageIOS extends BasePage implements ILoginPage {

    @iOSXCUITFindBy(accessibility = "username_field")
    private WebElement usernameField;

    @iOSXCUITFindBy(accessibility = "password_field")
    private WebElement passwordField;

    @iOSXCUITFindBy(accessibility = "login_button")
    private WebElement loginButton;

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeStaticText' AND name == 'error_label'")
    private WebElement errorMessage;

    @iOSXCUITFindBy(accessibility = "forgot_password_link")
    private WebElement forgotPasswordLink;

    @iOSXCUITFindBy(accessibility = "sign_up_link")
    private WebElement signUpLink;

    @iOSXCUITFindBy(accessibility = "app_logo")
    private WebElement appLogo;

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeSwitch' AND name == 'show_password'")
    private WebElement showPasswordToggle;

    @Override
    public LoginPageIOS enterUsername(String username) {
        log.info("Entering username: {}", username);
        sendKeys(usernameField, username);
        return this;
    }

    @Override
    public LoginPageIOS enterPassword(String password) {
        log.info("Entering password");
        sendKeys(passwordField, password);
        return this;
    }

    @Override
    public HomePageIOS clickLogin() {
        log.info("Clicking login button");
        hideKeyboard();
        click(loginButton);
        return new HomePageIOS();
    }

    @Override
    public LoginPageIOS clickLoginExpectingError() {
        log.info("Clicking login button (expecting error)");
        hideKeyboard();
        click(loginButton);
        return this;
    }

    @Override
    public String getErrorMessage() {
        return getText(errorMessage);
    }

    @Override
    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    @Override
    public boolean isLoginPageDisplayed() {
        return waitAndCheckVisibility(loginButton);
    }

    public LoginPageIOS togglePasswordVisibility() {
        click(showPasswordToggle);
        return this;
    }

    public LoginPageIOS clickForgotPassword() {
        click(forgotPasswordLink);
        return this;
    }

    public boolean isAppLogoDisplayed() {
        return isDisplayed(appLogo);
    }

    /**
     * Complete login flow in one call.
     */
    public HomePageIOS login(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }
}
