package com.companyname.omnitest.reporters;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Manages ThreadLocal ExtentTest instances for thread-safe reporting in parallel execution
 */
public class ExtentTestManager {
    
    private static final Logger logger = LogManager.getLogger(ExtentTestManager.class);
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    
    /**
     * Starts a test in ExtentReports
     * @param testName Name of the test
     * @param description Description of the test
     */
    public static synchronized void startTest(String testName, String description) {
        try {
            ExtentReports extent = ExtentManager.getInstance();
            ExtentTest test = extent.createTest(testName, description);
            extentTest.set(test);
            
            logger.info("Started ExtentTest: {}", testName);
            
        } catch (Exception e) {
            logger.error("Failed to start ExtentTest: {}", testName, e);
        }
    }
    
    /**
     * Gets the current thread's ExtentTest instance
     * @return ExtentTest instance for current thread
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }
    
    /**
     * Logs info message to the current test
     * @param message Message to log
     */
    public static void logInfo(String message) {
        ExtentTest test = getTest();
        if (test != null) {
            test.log(Status.INFO, message);
            logger.debug("Logged info to ExtentTest: {}", message);
        }
    }
    
    /**
     * Logs pass message to the current test
     * @param message Message to log
     */
    public static void logPass(String message) {
        ExtentTest test = getTest();
        if (test != null) {
            test.log(Status.PASS, message);
            logger.debug("Logged pass to ExtentTest: {}", message);
        }
    }
    
    /**
     * Logs fail message to the current test
     * @param message Message to log
     */
    public static void logFail(String message) {
        ExtentTest test = getTest();
        if (test != null) {
            test.log(Status.FAIL, message);
            logger.debug("Logged fail to ExtentTest: {}", message);
        }
    }
    
    /**
     * Logs skip message to the current test
     * @param message Message to log
     */
    public static void logSkip(String message) {
        ExtentTest test = getTest();
        if (test != null) {
            test.log(Status.SKIP, message);
            logger.debug("Logged skip to ExtentTest: {}", message);
        }
    }
    
    /**
     * Logs warning message to the current test
     * @param message Message to log
     */
    public static void logWarning(String message) {
        ExtentTest test = getTest();
        if (test != null) {
            test.log(Status.WARNING, message);
            logger.debug("Logged warning to ExtentTest: {}", message);
        }
    }
    
    /**
     * Adds screenshot to the current test
     * @param screenshotPath Path to the screenshot file
     * @param title Title for the screenshot
     */
    public static void addScreenshot(String screenshotPath, String title) {
        ExtentTest test = getTest();
        if (test != null && screenshotPath != null) {
            try {
                test.addScreenCaptureFromPath(screenshotPath, title);
                logger.debug("Added screenshot to ExtentTest: {}", screenshotPath);
            } catch (Exception e) {
                logger.error("Failed to add screenshot to ExtentTest: {}", screenshotPath, e);
            }
        }
    }
    
    /**
     * Adds screenshot with fail message
     * @param screenshotPath Path to the screenshot file
     * @param failMessage Failure message
     */
    public static void logFailWithScreenshot(String failMessage, String screenshotPath) {
        ExtentTest test = getTest();
        if (test != null) {
            try {
                if (screenshotPath != null) {
                    test.fail(failMessage).addScreenCaptureFromPath(screenshotPath);
                } else {
                    test.fail(failMessage);
                }
                logger.debug("Logged fail with screenshot to ExtentTest");
            } catch (Exception e) {
                logger.error("Failed to log fail with screenshot to ExtentTest", e);
                test.fail(failMessage);
            }
        }
    }
    
    /**
     * Assigns category to the current test
     * @param category Category name
     */
    public static void assignCategory(String category) {
        ExtentTest test = getTest();
        if (test != null && category != null) {
            test.assignCategory(category);
            logger.debug("Assigned category '{}' to ExtentTest", category);
        }
    }
    
    /**
     * Assigns author to the current test
     * @param author Author name
     */
    public static void assignAuthor(String author) {
        ExtentTest test = getTest();
        if (test != null && author != null) {
            test.assignAuthor(author);
            logger.debug("Assigned author '{}' to ExtentTest", author);
        }
    }
    
    /**
     * Creates a child test (for step-wise reporting)
     * @param stepName Name of the step
     * @param description Description of the step
     * @return Child ExtentTest instance
     */
    public static ExtentTest createStep(String stepName, String description) {
        ExtentTest test = getTest();
        if (test != null) {
            ExtentTest step = test.createNode(stepName, description);
            logger.debug("Created step '{}' in ExtentTest", stepName);
            return step;
        }
        return null;
    }
    
    /**
     * Ends the current test and removes it from ThreadLocal
     */
    public static void endTest() {
        ExtentTest test = extentTest.get();
        if (test != null) {
            extentTest.remove();
            logger.debug("Ended ExtentTest and removed from ThreadLocal");
        }
    }
    
    /**
     * Sets test status based on boolean result
     * @param passed Whether the test passed
     * @param passMessage Message for pass
     * @param failMessage Message for fail
     */
    public static void setTestStatus(boolean passed, String passMessage, String failMessage) {
        if (passed) {
            logPass(passMessage);
        } else {
            logFail(failMessage);
        }
    }
    
    /**
     * Logs exception details to the current test
     * @param throwable Exception to log
     */
    public static void logException(Throwable throwable) {
        ExtentTest test = getTest();
        if (test != null && throwable != null) {
            test.log(Status.FAIL, throwable);
            logger.debug("Logged exception to ExtentTest: {}", throwable.getMessage());
        }
    }
}