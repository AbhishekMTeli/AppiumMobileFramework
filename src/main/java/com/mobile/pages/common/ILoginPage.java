package com.mobile.pages.common;

/**
 * Interface defining the contract for Login page across platforms.
 * Enables platform-agnostic test writing.
 */
public interface ILoginPage {

    ILoginPage enterUsername(String username);

    ILoginPage enterPassword(String password);

    Object clickLogin();

    ILoginPage clickLoginExpectingError();

    String getErrorMessage();

    boolean isErrorMessageDisplayed();

    boolean isLoginPageDisplayed();
}
