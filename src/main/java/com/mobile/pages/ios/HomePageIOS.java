package com.mobile.pages.ios;

import com.mobile.base.BasePage;
import com.mobile.pages.common.IHomePage;
import com.mobile.pages.common.IProfilePage;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * iOS Home Page Object.
 */
public class HomePageIOS extends BasePage implements IHomePage {

    @iOSXCUITFindBy(accessibility = "home_title")
    private WebElement homeTitle;

    @iOSXCUITFindBy(accessibility = "search_bar")
    private WebElement searchBar;

    @iOSXCUITFindBy(accessibility = "profile_icon")
    private WebElement profileIcon;

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeCell'")
    private List<WebElement> listItems;

    @iOSXCUITFindBy(accessibility = "tab_bar_home")
    private WebElement tabHome;

    @iOSXCUITFindBy(accessibility = "tab_bar_explore")
    private WebElement tabExplore;

    @iOSXCUITFindBy(accessibility = "tab_bar_profile")
    private WebElement tabProfile;

    public boolean isHomePageDisplayed() {
        return waitAndCheckVisibility(homeTitle);
    }

    public String getPageTitle() {
        return getText(homeTitle);
    }

    public HomePageIOS tapSearch() {
        click(searchBar);
        return this;
    }

    public HomePageIOS typeInSearch(String query) {
        sendKeys(searchBar, query);
        return this;
    }

    @Override
    public IProfilePage goToProfile() {
        click(profileIcon);
        return new ProfilePageIOS();
    }

    public int getListItemCount() {
        return listItems.size();
    }

    public HomePageIOS scrollToListItem(String itemText) {
        scrollToText(itemText);
        return this;
    }

    public HomePageIOS navigateToExplore() {
        click(tabExplore);
        return this;
    }

    @Override
    public IProfilePage navigateToProfileTab() {
        click(tabProfile);
        return new ProfilePageIOS();
    }

    @Override
    public IHomePage openMenu() {
        // iOS typically uses swipe or navigation bar — no-op or override per app
        log.warn("openMenu() not implemented for iOS; override if needed");
        return this;
    }

    @Override
    public boolean isSearchBarDisplayed() {
        return isDisplayed(searchBar);
    }
}
