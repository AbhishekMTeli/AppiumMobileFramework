package com.mobile.pages.android;

import com.mobile.base.BasePage;
import com.mobile.pages.common.ILoginPage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/**
 * Android-specific Login Page Object.
 * Uses UiAutomator2 locator strategies.
 */
public class LoginPageAndroid extends BasePage implements ILoginPage {

    @AndroidFindBy(accessibility = "username_field")
    private WebElement usernameField;

    @AndroidFindBy(accessibility = "password_field")
    private WebElement passwordField;

    @AndroidFindBy(accessibility = "login_button")
    private WebElement loginButton;

    @AndroidFindBy(id = "com.example.app:id/error_message")
    private WebElement errorMessage;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Forgot Password?']")
    private WebElement forgotPasswordLink;

    @AndroidFindBy(id = "com.example.app:id/sign_up_link")
    private WebElement signUpLink;

    @AndroidFindBy(id = "com.example.app:id/show_password_toggle")
    private WebElement showPasswordToggle;

    @AndroidFindBy(id = "com.example.app:id/logo")
    private WebElement appLogo;

    @Override
    public LoginPageAndroid enterUsername(String username) {
        log.info("Entering username: {}", username);
        sendKeys(usernameField, username);
        return this;
    }

    @Override
    public LoginPageAndroid enterPassword(String password) {
        log.info("Entering password");
        sendKeys(passwordField, password);
        return this;
    }

    @Override
    public HomePageAndroid clickLogin() {
        log.info("Clicking login button");
        hideKeyboard();
        click(loginButton);
        return new HomePageAndroid();
    }

    @Override
    public LoginPageAndroid clickLoginExpectingError() {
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

    public LoginPageAndroid togglePasswordVisibility() {
        click(showPasswordToggle);
        return this;
    }

    public boolean isPasswordVisible() {
        String inputType = getAttribute(passwordField, "password");
        return "false".equals(inputType);
    }

    public LoginPageAndroid clickForgotPassword() {
        click(forgotPasswordLink);
        return this;
    }

    public LoginPageAndroid clickSignUp() {
        click(signUpLink);
        return this;
    }

    public boolean isAppLogoDisplayed() {
        return isDisplayed(appLogo);
    }

    /**
     * Complete login flow in one call.
     */
    public HomePageAndroid login(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }
}
