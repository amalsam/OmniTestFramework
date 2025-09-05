package com.companyname.omnitest.listeners;

import com.companyname.omnitest.base.BrowserFactory;
import com.companyname.omnitest.reporters.ExtentManager;
import com.companyname.omnitest.reporters.ExtentTestManager;
import com.companyname.omnitest.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG ITestListener implementation for ExtentReports logging and screenshot capture
 */
public class TestListener implements ITestListener {
    
    private static final Logger logger = LogManager.getLogger(TestListener.class);
    
    @Override
    public void onTestStart(ITestResult result) {
        logger.info("Test started: {}", result.getMethod().getMethodName());
        ExtentTestManager.logInfo("Test execution started: " + result.getMethod().getMethodName());
    }
    
    @Override
    public void onTestSuccess(ITestResult result) {
        logger.info("Test passed: {}", result.getMethod().getMethodName());
        ExtentTestManager.logPass("Test passed successfully: " + result.getMethod().getMethodName());
    }
    
    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        logger.error("Test failed: {}", testName, result.getThrowable());
        
        // Capture screenshot on failure
        try {
            WebDriver driver = BrowserFactory.getDriver();
            if (driver != null) {
                String screenshotPath = ScreenshotUtils.captureScreenshot(driver, testName + "_FAILED");
                if (screenshotPath != null) {
                    ExtentTestManager.logFailWithScreenshot(
                        "Test failed: " + result.getThrowable().getMessage(), 
                        screenshotPath
                    );
                } else {
                    ExtentTestManager.logFail("Test failed: " + result.getThrowable().getMessage());
                }
            } else {
                ExtentTestManager.logFail("Test failed: " + result.getThrowable().getMessage());
            }
        } catch (Exception e) {
            logger.error("Error capturing screenshot on test failure", e);
            ExtentTestManager.logFail("Test failed: " + result.getThrowable().getMessage());
        }
        
        // Log exception details
        ExtentTestManager.logException(result.getThrowable());
    }
    
    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        logger.warn("Test skipped: {}", testName);
        
        String skipReason = result.getThrowable() != null ? 
            result.getThrowable().getMessage() : "Test was skipped";
        ExtentTestManager.logSkip("Test skipped: " + skipReason);
    }
    
    @Override
    public void onFinish(org.testng.ITestContext context) {
        logger.info("Test suite finished: {}", context.getName());
        ExtentManager.flush();
    }
}