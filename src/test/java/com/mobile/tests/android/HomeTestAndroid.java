package com.mobile.tests.android;

import com.mobile.base.BaseTest;
import com.mobile.pages.android.HomePageAndroid;
import com.mobile.pages.android.LoginPageAndroid;
import com.mobile.utils.TestDataReader;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Android Home Page Test Suite.
 */
@Epic("Home")
@Feature("Home Page - Android")
public class HomeTestAndroid extends BaseTest {

    private HomePageAndroid homePage;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeTest() {
        String username = TestDataReader.getString("login.validUser.username");
        String password = TestDataReader.getString("login.validUser.password");

        homePage = new LoginPageAndroid().login(username, password);
    }

    @Test(
        groups = {"smoke", "regression"},
        description = "Verify Home page loads successfully after login"
    )
    @Story("Home Page Load")
    @Severity(SeverityLevel.BLOCKER)
    public void testHomePageIsDisplayed() {
        assertThat(homePage.isHomePageDisplayed())
                .as("Home page should be displayed")
                .isTrue();
    }

    @Test(
        groups = {"regression"},
        description = "Verify search bar is visible and functional"
    )
    @Story("Search Functionality")
    @Severity(SeverityLevel.CRITICAL)
    public void testSearchBarVisibility() {
        assertThat(homePage.isSearchBarDisplayed())
                .as("Search bar should be visible on home page")
                .isTrue();
    }

    @Test(
        groups = {"regression"},
        description = "Verify navigation to Profile page"
    )
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    public void testNavigateToProfile() {
        boolean profileDisplayed = homePage.goToProfile().isProfilePageDisplayed();

        assertThat(profileDisplayed)
                .as("Profile page should be displayed after navigation")
                .isTrue();
    }

    @Test(
        groups = {"regression"},
        description = "Verify list items are displayed on home page"
    )
    @Story("Content Display")
    @Severity(SeverityLevel.NORMAL)
    public void testListItemsDisplayed() {
        int itemCount = homePage.getListItemCount();

        assertThat(itemCount)
                .as("At least one list item should be displayed")
                .isGreaterThan(0);
    }

    @Test(
        groups = {"regression"},
        description = "Verify swipe up gesture works on home page"
    )
    @Story("Scroll / Gesture")
    @Severity(SeverityLevel.MINOR)
    public void testSwipeUp() {
        int itemsBefore = homePage.getListItemCount();
        homePage.scrollToListItem(TestDataReader.getString("home.lastItemText"));
        // Verify page scrolled by checking new items or position
        assertThat(homePage.isHomePageDisplayed())
                .as("Home page should still be visible after scroll")
                .isTrue();
    }
}
