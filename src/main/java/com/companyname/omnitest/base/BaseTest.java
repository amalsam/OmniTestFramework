package com.companyname.omnitest.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Parameters;
import com.companyname.omnitest.api.core.ApiClient;
import com.companyname.omnitest.db.DbManager;
import com.companyname.omnitest.models.TestData;
import com.companyname.omnitest.reporters.ExtentTestManager;
import com.companyname.omnitest.utils.ConfigReader;
import com.companyname.omnitest.utils.ScreenshotUtils;
import java.lang.reflect.Method;
import java.time.Duration;

/**
 * Parent class for all test classes
 * Handles setup/teardown, manages driver, ExtentReports, and TestData
 */
public class BaseTest {
    
    private static final Logger logger = LogManager.getLogger(BaseTest.class);
    
    protected WebDriver driver;
    protected ApiClient apiClient;
    protected DbManager dbManager;
    protected TestData testData;
    
    /**
     * Setup method executed before each test method
     * Initializes WebDriver, ExtentTest, ApiClient, and DbManager
     */
    @BeforeSuite(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@org.testng.annotations.Optional("chrome") String browser) {
        try {
            logger.info("Starting test setup for method: {}");
            
            // Get browser from parameter or config
            String browserType = (browser != null) ? browser : ConfigReader.getProperty("browser", "chrome");
            
            // Initialize WebDriver
            driver = BrowserFactory.createDriver(browserType);
            configureDriver();
            
            // Initialize ExtentTest for reporting
           // ExtentTestManager.startTest(, getTestDescription());
            
            // Initialize API Client
            apiClient = new ApiClient();
            
            // Initialize Database Manager
            dbManager = new DbManager();
            
           // logger.info("Test setup completed successfully for method: {}", method.getName());
            
        } catch (Exception e) {
          //  logger.error("Failed to setup test for method: {}", method.getName(), e);
            throw new RuntimeException("Test setup failed", e);
        }
    }
    
    /**
     * Teardown method executed after each test method
     * Quits driver and flushes ExtentTest
     */
    @AfterSuite(alwaysRun = true)
    public void tearDown() {
        try {
            logger.info("Starting test teardown ");
            
            // Close database connections
            if (dbManager != null) {
                dbManager.closeConnection();
            }
            
            // Quit WebDriver
            BrowserFactory.quitDriver();
            
            // End ExtentTest
            ExtentTestManager.endTest();
            
            logger.info("Test teardown completed successfully for method: {}");
            
        } catch (Exception e) {
            logger.error("Error during test teardown for method: {}", e);
        }
    }
    
    /**
     * Configures WebDriver with timeouts and window settings
     */
    private void configureDriver() {
        // Set timeouts
        int implicitWait = Integer.parseInt(ConfigReader.getProperty("timeout.implicit", "10"));
        int pageLoadTimeout = Integer.parseInt(ConfigReader.getProperty("timeout.pageload", "30"));
        
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        
        // Maximize window unless specified otherwise
        boolean maximizeWindow = Boolean.parseBoolean(ConfigReader.getProperty("browser.maximize", "true"));
        if (maximizeWindow) {
            driver.manage().window().maximize();
        }
        
        logger.info("WebDriver configured with timeouts and window settings");
    }
    
    /**
     * Gets test description from method annotations or returns method name
     */
    private String getTestDescription(Method method) {
        // Try to get description from TestNG @Test annotation
        org.testng.annotations.Test testAnnotation = method.getAnnotation(org.testng.annotations.Test.class);
        if (testAnnotation != null && !testAnnotation.description().isEmpty()) {
            return testAnnotation.description();
        }
        
        // Fallback to method name
        return "Test method: " + method.getName();
    }
    
    /**
     * Captures screenshot and returns the file path
     * Used for test failure reporting
     */
    protected String captureScreenshot(String testName) {
        try {
            return ScreenshotUtils.captureScreenshot(driver, testName);
        } catch (Exception e) {
            logger.error("Failed to capture screenshot for test: {}", testName, e);
            return null;
        }
    }
    
    /**
     * Navigates to a URL
     */
    protected void navigateToUrl(String url) {
        logger.info("Navigating to URL: {}", url);
        driver.get(url);
    }
    
    /**
     * Gets the base URL from configuration
     */
    protected String getBaseUrl() {
        return ConfigReader.getProperty("app.url", "http://localhost:8080");
    }
    
    /**
     * Sets test data for the current test
     */
    protected void setTestData(TestData testData) {
        this.testData = testData;
        logger.info("Test data set for current test");
    }
    
    /**
     * Gets the current test data
     */
    protected TestData getTestData() {
        return this.testData;
    }
}