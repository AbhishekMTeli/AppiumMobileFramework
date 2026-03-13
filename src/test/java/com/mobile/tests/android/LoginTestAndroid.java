package com.mobile.tests.android;

import com.mobile.base.BaseTest;
import com.mobile.listeners.RetryAnalyzer;
import com.mobile.pages.android.HomePageAndroid;
import com.mobile.pages.android.LoginPageAndroid;
import com.mobile.pages.common.ILoginPage;
import com.mobile.utils.TestDataReader;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Android Login Test Suite.
 * Covers: valid login, invalid login, empty fields, field validation, UI checks.
 */
@Epic("Authentication")
@Feature("Login - Android")
public class LoginTestAndroid extends BaseTest {

    // ===================== Data Providers =====================

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentialsData() {
        return new Object[][] {
                {"invalid_user@test.com", "wrongpassword", "Invalid credentials. Please try again."},
                {"",                      "password123",   "Username is required."},
                {"user@test.com",         "",              "Password is required."},
                {"",                      "",              "Username is required."},
                {"notanemail",            "password123",   "Please enter a valid email address."},
        };
    }

    // ===================== Test Cases =====================

    @Test(
        groups = {"smoke", "regression", "login"},
        description = "Verify successful login with valid credentials",
        retryAnalyzer = RetryAnalyzer.class
    )
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("User should be able to login successfully with valid username and password")
    public void testValidLogin() {
        String username = TestDataReader.getString("login.validUser.username");
        String password = TestDataReader.getString("login.validUser.password");

        HomePageAndroid homePage = new LoginPageAndroid()
                .enterUsername(username)
                .enterPassword(password)
                .clickLogin();

        assertThat(homePage.isHomePageDisplayed())
                .as("Home page should be displayed after successful login")
                .isTrue();
    }

    @Test(
        groups = {"regression", "login"},
        description = "Verify login fails with invalid credentials",
        dataProvider = "invalidCredentials",
        retryAnalyzer = RetryAnalyzer.class
    )
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("User should see error message when logging in with invalid credentials")
    public void testInvalidLogin(String username, String password, String expectedError) {
        LoginPageAndroid loginPage = new LoginPageAndroid()
                .enterUsername(username)
                .enterPassword(password)
                .clickLoginExpectingError();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(loginPage.isErrorMessageDisplayed())
                .as("Error message should be displayed")
                .isTrue();
        softly.assertThat(loginPage.getErrorMessage())
                .as("Error message text")
                .isEqualTo(expectedError);
        softly.assertAll();
    }

    @Test(
        groups = {"smoke", "regression", "login"},
        description = "Verify login page UI elements are displayed"
    )
    @Story("Login Page UI")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginPageUI() {
        LoginPageAndroid loginPage = new LoginPageAndroid();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(loginPage.isLoginPageDisplayed())
                .as("Login button should be visible")
                .isTrue();
        softly.assertThat(loginPage.isAppLogoDisplayed())
                .as("App logo should be visible")
                .isTrue();
        softly.assertAll();
    }

    @Test(
        groups = {"regression", "login"},
        description = "Verify password show/hide toggle functionality"
    )
    @Story("Password Visibility Toggle")
    @Severity(SeverityLevel.MINOR)
    public void testPasswordVisibilityToggle() {
        LoginPageAndroid loginPage = new LoginPageAndroid()
                .enterPassword("secretPassword");

        assertThat(loginPage.isPasswordVisible())
                .as("Password should be masked by default")
                .isFalse();

        loginPage.togglePasswordVisibility();

        assertThat(loginPage.isPasswordVisible())
                .as("Password should be visible after toggle")
                .isTrue();
    }

    @Test(
        groups = {"regression", "login"},
        description = "Verify successful logout returns user to login page"
    )
    @Story("Logout")
    @Severity(SeverityLevel.CRITICAL)
    public void testLogout() {
        String username = TestDataReader.getString("login.validUser.username");
        String password = TestDataReader.getString("login.validUser.password");

        ILoginPage loginPage = new LoginPageAndroid()
                .login(username, password)
                .goToProfile()
                .logout();

        assertThat(loginPage.isLoginPageDisplayed())
                .as("User should be redirected to login page after logout")
                .isTrue();
    }
}
