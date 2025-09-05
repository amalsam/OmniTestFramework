package com.companyname.omnitest.utils;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import com.companyname.omnitest.constants.Constants;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for capturing screenshots
 */
public class ScreenshotUtils {
    
    private static final Logger logger = LogManager.getLogger(ScreenshotUtils.class);
    
    /**
     * Captures screenshot and returns the file path
     * @param driver WebDriver instance
     * @param testName Name of the test for filename
     * @return Full path to the screenshot file
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        try {
            // Create screenshots directory if it doesn't exist
            File screenshotDir = new File(Constants.SCREENSHOTS_DIRECTORY);
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }
            
            // Generate filename with timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern(Constants.TIMESTAMP_FORMAT));
            String filename = Constants.SCREENSHOT_PREFIX + sanitizeFilename(testName) + "_" + timestamp + "." + Constants.SCREENSHOT_FORMAT;
            String filePath = Constants.SCREENSHOTS_DIRECTORY + filename;
            
            // Capture screenshot
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);
            File destinationFile = new File(filePath);
            
            // Copy file to destination
            FileUtils.copyFile(sourceFile, destinationFile);
            
            logger.info("Screenshot captured successfully: {}", filePath);
            return destinationFile.getAbsolutePath();
            
        } catch (IOException e) {
            logger.error("Failed to capture screenshot for test: {}", testName, e);
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error while capturing screenshot for test: {}", testName, e);
            return null;
        }
    }
    
    /**
     * Captures screenshot with custom filename
     * @param driver WebDriver instance
     * @param customFilename Custom filename (without extension)
     * @return Full path to the screenshot file
     */
    public static String captureScreenshotWithCustomName(WebDriver driver, String customFilename) {
        try {
            // Create screenshots directory if it doesn't exist
            File screenshotDir = new File(Constants.SCREENSHOTS_DIRECTORY);
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }
            
            String filename = sanitizeFilename(customFilename) + "." + Constants.SCREENSHOT_FORMAT;
            String filePath = Constants.SCREENSHOTS_DIRECTORY + filename;
            
            // Capture screenshot
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);
            File destinationFile = new File(filePath);
            
            // Copy file to destination
            FileUtils.copyFile(sourceFile, destinationFile);
            
            logger.info("Screenshot captured with custom name: {}", filePath);
            return destinationFile.getAbsolutePath();
            
        } catch (IOException e) {
            logger.error("Failed to capture screenshot with custom name: {}", customFilename, e);
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error while capturing screenshot with custom name: {}", customFilename, e);
            return null;
        }
    }
    
    /**
     * Captures screenshot and returns as byte array
     * @param driver WebDriver instance
     * @return Screenshot as byte array
     */
    public static byte[] captureScreenshotAsBytes(WebDriver driver) {
        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            return takesScreenshot.getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            logger.error("Failed to capture screenshot as bytes", e);
            return new byte[0];
        }
    }
    
    /**
     * Captures screenshot and returns as base64 string
     * @param driver WebDriver instance
     * @return Screenshot as base64 string
     */
    public static String captureScreenshotAsBase64(WebDriver driver) {
        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            return takesScreenshot.getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            logger.error("Failed to capture screenshot as base64", e);
            return "";
        }
    }
    
    /**
     * Sanitizes filename by removing invalid characters
     * @param filename Original filename
     * @return Sanitized filename
     */
    private static String sanitizeFilename(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return "screenshot";
        }
        
        // Replace invalid characters with underscore
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
    
    /**
     * Deletes old screenshots (older than specified days)
     * @param daysToKeep Number of days to keep screenshots
     */
    public static void cleanupOldScreenshots(int daysToKeep) {
        try {
            File screenshotDir = new File(Constants.SCREENSHOTS_DIRECTORY);
            if (!screenshotDir.exists()) {
                return;
            }
            
            File[] files = screenshotDir.listFiles();
            if (files == null) {
                return;
            }
            
            long cutoffTime = System.currentTimeMillis() - (daysToKeep * 24L * 60L * 60L * 1000L);
            int deletedCount = 0;
            
            for (File file : files) {
                if (file.isFile() && file.getName().startsWith(Constants.SCREENSHOT_PREFIX) && 
                    file.lastModified() < cutoffTime) {
                    if (file.delete()) {
                        deletedCount++;
                    }
                }
            }
            
            logger.info("Cleaned up {} old screenshots (older than {} days)", deletedCount, daysToKeep);
            
        } catch (Exception e) {
            logger.error("Error cleaning up old screenshots", e);
        }
    }
    
    /**
     * Gets the screenshot directory path
     * @return Screenshot directory path
     */
    public static String getScreenshotDirectory() {
        return Constants.SCREENSHOTS_DIRECTORY;
    }
    
    /**
     * Checks if screenshot directory exists and creates it if necessary
     * @return true if directory exists or was created successfully
     */
    public static boolean ensureScreenshotDirectoryExists() {
        try {
            File screenshotDir = new File(Constants.SCREENSHOTS_DIRECTORY);
            if (!screenshotDir.exists()) {
                boolean created = screenshotDir.mkdirs();
                if (created) {
                    logger.info("Created screenshot directory: {}", Constants.SCREENSHOTS_DIRECTORY);
                }
                return created;
            }
            return true;
        } catch (Exception e) {
            logger.error("Failed to create screenshot directory: {}", Constants.SCREENSHOTS_DIRECTORY, e);
            return false;
        }
    }
}