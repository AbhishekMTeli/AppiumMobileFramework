package com.mobile.pages.android;

import com.mobile.base.BasePage;
import com.mobile.pages.common.ILoginPage;
import com.mobile.pages.common.IProfilePage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/**
 * Android Profile Page Object.
 */
public class ProfilePageAndroid extends BasePage implements IProfilePage {

    @AndroidFindBy(id = "com.example.app:id/profile_name")
    private WebElement profileName;

    @AndroidFindBy(id = "com.example.app:id/profile_email")
    private WebElement profileEmail;

    @AndroidFindBy(id = "com.example.app:id/edit_profile_btn")
    private WebElement editProfileButton;

    @AndroidFindBy(id = "com.example.app:id/logout_btn")
    private WebElement logoutButton;

    @AndroidFindBy(id = "com.example.app:id/settings_btn")
    private WebElement settingsButton;

    @AndroidFindBy(id = "com.example.app:id/profile_avatar")
    private WebElement profileAvatar;

    public boolean isProfilePageDisplayed() {
        return waitAndCheckVisibility(profileName);
    }

    public String getDisplayedName() {
        return getText(profileName);
    }

    public String getDisplayedEmail() {
        return getText(profileEmail);
    }

    @Override
    public ILoginPage logout() {
        log.info("Logging out");
        click(logoutButton);
        return new LoginPageAndroid();
    }

    public ProfilePageAndroid tapEditProfile() {
        click(editProfileButton);
        return this;
    }

    public boolean isAvatarDisplayed() {
        return isDisplayed(profileAvatar);
    }
}
