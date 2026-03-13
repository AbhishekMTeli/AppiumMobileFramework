package com.mobile.tests.ios;

import com.mobile.base.BaseTest;
import com.mobile.listeners.RetryAnalyzer;
import com.mobile.pages.ios.HomePageIOS;
import com.mobile.pages.ios.LoginPageIOS;
import com.mobile.pages.common.ILoginPage;
import com.mobile.utils.TestDataReader;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * iOS Login Test Suite.
 */
@Epic("Authentication")
@Feature("Login - iOS")
public class LoginTestIOS extends BaseTest {

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentialsData() {
        return new Object[][] {
                {"invalid_user@test.com", "wrongpassword", "Invalid credentials. Please try again."},
                {"",                      "password123",   "Username is required."},
                {"user@test.com",         "",              "Password is required."},
        };
    }

    @Test(
        groups = {"smoke", "regression", "login"},
        description = "Verify successful login with valid credentials on iOS",
        retryAnalyzer = RetryAnalyzer.class
    )
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    public void testValidLogin() {
        String username = TestDataReader.getString("login.validUser.username");
        String password = TestDataReader.getString("login.validUser.password");

        HomePageIOS homePage = new LoginPageIOS()
                .enterUsername(username)
                .enterPassword(password)
                .clickLogin();

        assertThat(homePage.isHomePageDisplayed())
                .as("Home page should be displayed after successful login")
                .isTrue();
    }

    @Test(
        groups = {"regression", "login"},
        description = "Verify login fails with invalid credentials on iOS",
        dataProvider = "invalidCredentials"
    )
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    public void testInvalidLogin(String username, String password, String expectedError) {
        LoginPageIOS loginPage = new LoginPageIOS()
                .enterUsername(username)
                .enterPassword(password)
                .clickLoginExpectingError();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(loginPage.isErrorMessageDisplayed()).isTrue();
        softly.assertThat(loginPage.getErrorMessage()).isEqualTo(expectedError);
        softly.assertAll();
    }

    @Test(
        groups = {"smoke", "regression", "login"},
        description = "Verify login page UI elements on iOS"
    )
    @Story("Login Page UI")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginPageUI() {
        LoginPageIOS loginPage = new LoginPageIOS();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(loginPage.isLoginPageDisplayed()).isTrue();
        softly.assertThat(loginPage.isAppLogoDisplayed()).isTrue();
        softly.assertAll();
    }

    @Test(
        groups = {"regression", "login"},
        description = "Verify successful logout returns user to login page on iOS"
    )
    @Story("Logout")
    @Severity(SeverityLevel.CRITICAL)
    public void testLogout() {
        String username = TestDataReader.getString("login.validUser.username");
        String password = TestDataReader.getString("login.validUser.password");

        ILoginPage loginPage = new LoginPageIOS()
                .login(username, password)
                .goToProfile()
                .logout();

        assertThat(loginPage.isLoginPageDisplayed())
                .as("User should be redirected to login page after logout")
                .isTrue();
    }
}
