package com.companyname.omnitest.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import com.companyname.omnitest.utils.ConfigReader;

/**
 * Factory class to create WebDriver instances thread-locally for parallel execution
 * Supports Chrome, Firefox, and Edge browsers with customizable options
 */
public class BrowserFactory {
    
    private static final Logger logger = LogManager.getLogger(BrowserFactory.class);
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    
    /**
     * Creates and returns WebDriver instance based on browser type
     * @param browserType The browser type (chrome, firefox, edge)
     * @return WebDriver instance
     */
    public static WebDriver createDriver(String browserType) {
        logger.info("Creating WebDriver instance for browser: {}", browserType);
        
        try {
            WebDriver webDriver;
            
            switch (browserType.toLowerCase()) {
                case "chrome":
                    webDriver = createChromeDriver();
                    break;
                case "firefox":
                    webDriver = createFirefoxDriver();
                    break;
                case "edge":
                    webDriver = createEdgeDriver();
                    break;
                default:
                    logger.warn("Unsupported browser type: {}. Defaulting to Chrome", browserType);
                    webDriver = createChromeDriver();
            }
            
            driver.set(webDriver);
            logger.info("WebDriver instance created successfully for browser: {}", browserType);
            return webDriver;
            
        } catch (Exception e) {
            logger.error("Failed to create WebDriver instance for browser: {}", browserType, e);
            throw new RuntimeException("Failed to create WebDriver instance", e);
        }
    }
    
    /**
     * Creates Chrome WebDriver with optimized options
     * @return ChromeDriver instance
     */
    private static WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        
        // Add common Chrome options
        options.addArguments("--disable-web-security");
        options.addArguments("--disable-features=VizDisplayCompositor");
        options.addArguments("--disable-extensions");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        
        // Read headless mode from config
        boolean headless = Boolean.parseBoolean(ConfigReader.getProperty("browser.headless", "false"));
        if (headless) {
            options.addArguments("--headless");
            logger.info("Running Chrome in headless mode");
        }
        
        return new ChromeDriver(options);
    }
    
    /**
     * Creates Firefox WebDriver with optimized options
     * @return FirefoxDriver instance
     */
    private static WebDriver createFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();
        
        FirefoxOptions options = new FirefoxOptions();
        
        // Read headless mode from config
        boolean headless = Boolean.parseBoolean(ConfigReader.getProperty("browser.headless", "false"));
        if (headless) {
            options.addArguments("--headless");
            logger.info("Running Firefox in headless mode");
        }
        
        return new FirefoxDriver(options);
    }
    
    /**
     * Creates Edge WebDriver with optimized options
     * @return EdgeDriver instance
     */
    private static WebDriver createEdgeDriver() {
        WebDriverManager.edgedriver().setup();
        
        EdgeOptions options = new EdgeOptions();
        
        // Add common Edge options
        options.addArguments("--disable-web-security");
        options.addArguments("--disable-extensions");
        options.addArguments("--no-sandbox");
        
        // Read headless mode from config
        boolean headless = Boolean.parseBoolean(ConfigReader.getProperty("browser.headless", "false"));
        if (headless) {
            options.addArguments("--headless");
            logger.info("Running Edge in headless mode");
        }
        
        return new EdgeDriver(options);
    }
    
    /**
     * Gets the current thread's WebDriver instance
     * @return WebDriver instance for current thread
     */
    public static WebDriver getDriver() {
        return driver.get();
    }
    
    /**
     * Quits the WebDriver and removes it from ThreadLocal
     */
    public static void quitDriver() {
        WebDriver webDriver = driver.get();
        if (webDriver != null) {
            try {
                webDriver.quit();
                logger.info("WebDriver instance quit successfully");
            } catch (Exception e) {
                logger.error("Error while quitting WebDriver", e);
            } finally {
                driver.remove();
            }
        }
    }
}