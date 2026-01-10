package com.companyname.omnitest.tests.web;

import com.companyname.omnitest.base.BaseTest;
import com.companyname.omnitest.reporters.ExtentTestManager;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {
    
    @Test(description = "Verify Google homepage loads successfully")
    public void googleHomepageTest() {
        ExtentTestManager.logInfo("Starting Google homepage test");       
        driver.get("https://hirewave.online");
        ExtentTestManager.logInfo("Navigated to Google homepage");    
        // Verify page loaded
        String title = driver.getTitle();
        ExtentTestManager.logInfo("Page title: " + title);
        Assert.assertTrue(title.contains("HireWave"), "Page title should contain 'HireWave'");
        ExtentTestManager.logPass("HireWave homepage loaded successfully with correct title");
    }
       
}