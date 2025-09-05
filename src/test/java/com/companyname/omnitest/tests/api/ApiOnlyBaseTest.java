package com.companyname.omnitest.tests.api;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import com.companyname.omnitest.api.core.ApiClient;
import com.companyname.omnitest.db.DbManager;
import com.companyname.omnitest.models.TestData;
import com.companyname.omnitest.reporters.ExtentTestManager;

import java.lang.reflect.Method;

/**
 * Base class for API-only tests (without WebDriver)
 */
public class ApiOnlyBaseTest {
    
    private static final Logger logger = LogManager.getLogger(ApiOnlyBaseTest.class);
    
    protected ApiClient apiClient;
    protected DbManager dbManager;
    protected TestData testData;
    
    /**
     * Setup method executed before each test method
     * Initializes ApiClient and DbManager only (no WebDriver)
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        try {
            logger.info("Starting API test setup for method: {}", method.getName());
            
            // Initialize ExtentTest for reporting
            ExtentTestManager.startTest(method.getName(), getTestDescription(method));
            
            // Initialize API Client
            apiClient = new ApiClient();
            
            // Initialize Database Manager
            dbManager = new DbManager();
            
            logger.info("API test setup completed successfully for method: {}", method.getName());
            
        } catch (Exception e) {
            logger.error("Failed to setup API test for method: {}", method.getName(), e);
            throw new RuntimeException("API test setup failed", e);
        }
    }
    
    /**
     * Teardown method executed after each test method
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown(Method method) {
        try {
            logger.info("Starting API test teardown for method: {}", method.getName());
            
            // Close database connections
            if (dbManager != null) {
                dbManager.closeConnection();
            }
            
            // End ExtentTest
            ExtentTestManager.endTest();
            
            logger.info("API test teardown completed successfully for method: {}", method.getName());
            
        } catch (Exception e) {
            logger.error("Error during API test teardown for method: {}", method.getName(), e);
        }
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
        return "API Test method: " + method.getName();
    }
    
    /**
     * Sets test data for the current test
     */
    protected void setTestData(TestData testData) {
        this.testData = testData;
        logger.info("Test data set for current API test");
    }
    
    /**
     * Gets the current test data
     */
    protected TestData getTestData() {
        return this.testData;
    }
}