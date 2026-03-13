package com.mobile.pages.common;

/**
 * Interface defining the contract for Home page across platforms.
 * Enables platform-agnostic test writing.
 */
public interface IHomePage {

    boolean isHomePageDisplayed();

    String getPageTitle();

    IHomePage tapSearch();

    IHomePage typeInSearch(String query);

    IProfilePage goToProfile();

    int getListItemCount();

    IHomePage scrollToListItem(String itemText);

    IHomePage navigateToExplore();

    IProfilePage navigateToProfileTab();

    IHomePage openMenu();

    boolean isSearchBarDisplayed();
}
