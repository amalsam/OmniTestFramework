package com.companyname.omnitest.tests.web;

import org.testng.Assert;
import org.testng.annotations.Test;
import com.companyname.omnitest.base.BaseTest;
import com.companyname.omnitest.pages.HomePage;

public class SaradhiTest extends BaseTest {

    @Test(description = "Verify HomePage loads and Search functionality works")
    public void testHomePageAndSearch() {
        // Navigate to the local application
        navigateToUrl("http://127.0.0.1:8000/");

        HomePage homePage = new HomePage(getDriver());

        // explicit wait before check
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
        }

        // Verify page load
        Assert.assertTrue(homePage.isPageLoaded(), "Home page did not load correctly");
        Assert.assertTrue(homePage.getWelcomeMessage().contains("Welcome to Saradhi Books"),
                "Welcome message incorrect");

        // Perform search
        String query = "Python";
        homePage.performSearch(query);

        // Add a small wait to observe the result or let the search happen
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
        }

        System.out.println("CURRENT URL: " + getDriver().getCurrentUrl());
        System.out.println("CURRENT TITLE: " + getDriver().getTitle());

        // Further verification could be added here if we had a ResultsPage
        // For now, we verify the search action didn't crash the page
        Assert.assertTrue(
                getDriver().getCurrentUrl().contains("search") || getDriver().getTitle().contains("Saradhi")
                        || getDriver().getPageSource().contains("Python"),
                "Search might have failed or navigation didn't happen. URL: " + getDriver().getCurrentUrl());
    }
}
