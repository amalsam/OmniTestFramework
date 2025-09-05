package com.companyname.omnitest.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;

/**
 * Example HomePage class using Page Factory pattern
 */
public class HomePage {
    
    private static final Logger logger = LogManager.getLogger(HomePage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    
    // Page elements using PageFactory
    @FindBy(css = "h1, .welcome-message, [data-testid='welcome']")
    private WebElement welcomeMessage;
    
    @FindBy(css = "nav, .navigation, [data-testid='navigation']")
    private WebElement navigationMenu;
    
    @FindBy(css = ".user-profile, [data-testid='user-profile']")
    private WebElement userProfile;
    
    @FindBy(css = ".logout-button, [data-testid='logout']")
    private WebElement logoutButton;
    
    @FindBy(css = ".dashboard-link, [data-testid='dashboard']")
    private WebElement dashboardLink;
    
    @FindBy(css = ".search-box, [data-testid='search']")
    private WebElement searchBox;
    
    /**
     * Constructor
     * @param driver WebDriver instance
     */
    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
        logger.info("HomePage initialized");
    }
    
    /**
     * Checks if the home page is loaded by verifying key elements
     * @return true if page is loaded, false otherwise
     */
    public boolean isPageLoaded() {
        try {
            wait.until(ExpectedConditions.visibilityOf(welcomeMessage));
            logger.info("Home page loaded successfully");
            return true;
        } catch (Exception e) {
            logger.warn("Home page not loaded: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets the welcome message text
     * @return Welcome message text
     */
    public String getWelcomeMessage() {
        try {
            wait.until(ExpectedConditions.visibilityOf(welcomeMessage));
            String message = welcomeMessage.getText();
            logger.info("Welcome message retrieved: {}", message);
            return message;
        } catch (Exception e) {
            logger.error("Failed to get welcome message: {}", e.getMessage());
            return "";
        }
    }
    
    /**
     * Checks if navigation menu is visible
     * @return true if navigation is visible, false otherwise
     */
    public boolean isNavigationVisible() {
        try {
            return navigationMenu.isDisplayed();
        } catch (Exception e) {
            logger.debug("Navigation menu not visible: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if user profile section is visible
     * @return true if user profile is visible, false otherwise
     */
    public boolean isUserProfileVisible() {
        try {
            return userProfile.isDisplayed();
        } catch (Exception e) {
            logger.debug("User profile not visible: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Clicks on the dashboard link
     */
    public void clickDashboard() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(dashboardLink));
            dashboardLink.click();
            logger.info("Clicked on dashboard link");
        } catch (Exception e) {
            logger.error("Failed to click dashboard link: {}", e.getMessage());
            throw new RuntimeException("Could not click dashboard link", e);
        }
    }
    
    /**
     * Performs search with the given query
     * @param searchQuery The search term
     */
    public void performSearch(String searchQuery) {
        try {
            wait.until(ExpectedConditions.visibilityOf(searchBox));
            searchBox.clear();
            searchBox.sendKeys(searchQuery);
            searchBox.submit();
            logger.info("Performed search with query: {}", searchQuery);
        } catch (Exception e) {
            logger.error("Failed to perform search with query '{}': {}", searchQuery, e.getMessage());
            throw new RuntimeException("Could not perform search", e);
        }
    }
    
    /**
     * Logs out from the application
     */
    public void logout() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(logoutButton));
            logoutButton.click();
            logger.info("Clicked logout button");
        } catch (Exception e) {
            logger.error("Failed to logout: {}", e.getMessage());
            throw new RuntimeException("Could not logout", e);
        }
    }
    
    /**
     * Gets the page title
     * @return Page title
     */
    public String getPageTitle() {
        String title = driver.getTitle();
        logger.info("Page title: {}", title);
        return title;
    }
    
    /**
     * Waits for page to fully load
     * @param timeoutSeconds Maximum time to wait in seconds
     * @return true if page loaded, false if timeout
     */
    public boolean waitForPageLoad(int timeoutSeconds) {
        try {
            WebDriverWait pageWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            pageWait.until(ExpectedConditions.visibilityOf(welcomeMessage));
            pageWait.until(ExpectedConditions.visibilityOf(navigationMenu));
            logger.info("Page loaded within {} seconds", timeoutSeconds);
            return true;
        } catch (Exception e) {
            logger.warn("Page did not load within {} seconds: {}", timeoutSeconds, e.getMessage());
            return false;
        }
    }
}