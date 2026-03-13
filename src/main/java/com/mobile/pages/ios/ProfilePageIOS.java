package com.mobile.pages.ios;

import com.mobile.base.BasePage;
import com.mobile.pages.common.ILoginPage;
import com.mobile.pages.common.IProfilePage;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

/**
 * iOS Profile Page Object.
 */
public class ProfilePageIOS extends BasePage implements IProfilePage {

    @iOSXCUITFindBy(accessibility = "profile_name_label")
    private WebElement profileName;

    @iOSXCUITFindBy(accessibility = "profile_email_label")
    private WebElement profileEmail;

    @iOSXCUITFindBy(accessibility = "edit_profile_button")
    private WebElement editProfileButton;

    @iOSXCUITFindBy(accessibility = "logout_button")
    private WebElement logoutButton;

    @iOSXCUITFindBy(accessibility = "settings_button")
    private WebElement settingsButton;

    @iOSXCUITFindBy(accessibility = "profile_avatar")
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
        return new LoginPageIOS();
    }

    public ProfilePageIOS tapEditProfile() {
        click(editProfileButton);
        return this;
    }

    public boolean isAvatarDisplayed() {
        return isDisplayed(profileAvatar);
    }
}
