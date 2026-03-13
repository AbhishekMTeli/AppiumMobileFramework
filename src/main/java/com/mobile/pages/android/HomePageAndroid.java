package com.mobile.pages.android;

import com.mobile.base.BasePage;
import com.mobile.pages.common.IHomePage;
import com.mobile.pages.common.IProfilePage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Android Home Page Object.
 */
public class HomePageAndroid extends BasePage implements IHomePage {

    @AndroidFindBy(accessibility = "home_title")
    private WebElement homeTitle;

    @AndroidFindBy(id = "com.example.app:id/nav_menu")
    private WebElement hamburgerMenu;

    @AndroidFindBy(id = "com.example.app:id/search_bar")
    private WebElement searchBar;

    @AndroidFindBy(id = "com.example.app:id/profile_icon")
    private WebElement profileIcon;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='com.example.app:id/item_title']")
    private List<WebElement> listItems;

    @AndroidFindBy(id = "com.example.app:id/bottom_nav_home")
    private WebElement bottomNavHome;

    @AndroidFindBy(id = "com.example.app:id/bottom_nav_explore")
    private WebElement bottomNavExplore;

    @AndroidFindBy(id = "com.example.app:id/bottom_nav_profile")
    private WebElement bottomNavProfile;

    public boolean isHomePageDisplayed() {
        return waitAndCheckVisibility(homeTitle);
    }

    public String getPageTitle() {
        return getText(homeTitle);
    }

    public HomePageAndroid tapSearch() {
        click(searchBar);
        return this;
    }

    public HomePageAndroid typeInSearch(String query) {
        sendKeys(searchBar, query);
        return this;
    }

    @Override
    public IProfilePage goToProfile() {
        click(profileIcon);
        return new ProfilePageAndroid();
    }

    public int getListItemCount() {
        return listItems.size();
    }

    public HomePageAndroid scrollToListItem(String itemText) {
        scrollToText(itemText);
        return this;
    }

    public HomePageAndroid navigateToExplore() {
        click(bottomNavExplore);
        return this;
    }

    public ProfilePageAndroid navigateToProfileTab() {
        click(bottomNavProfile);
        return new ProfilePageAndroid();
    }

    public HomePageAndroid openMenu() {
        click(hamburgerMenu);
        return this;
    }

    public boolean isSearchBarDisplayed() {
        return isDisplayed(searchBar);
    }
}
