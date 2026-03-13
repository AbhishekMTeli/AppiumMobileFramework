package com.mobile.pages.common;

/**
 * Interface defining the contract for Profile page across platforms.
 * Enables platform-agnostic test writing.
 */
public interface IProfilePage {

    boolean isProfilePageDisplayed();

    String getDisplayedName();

    String getDisplayedEmail();

    ILoginPage logout();

    IProfilePage tapEditProfile();

    boolean isAvatarDisplayed();
}
