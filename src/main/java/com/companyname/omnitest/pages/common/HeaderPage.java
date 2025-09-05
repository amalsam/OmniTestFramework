package com.companyname.omnitest.pages.common;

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
 * Example of a common page component - Header
 * Represents the header section that appears on multiple pages
 */
public class HeaderPage {
    
    private static final Logger logger = LogManager.getLogger(HeaderPage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    
    // Header elements
    @FindBy(css = ".header, header, [data-testid='header']")
    private WebElement headerContainer;
    
    @FindBy(css = ".logo, [data-testid='logo']")
    private WebElement logo;
    
    @FindBy(css = ".main-menu, .primary-nav, [data-testid='main-menu']")
    private WebElement mainMenu;
    
    @FindBy(css = ".user-menu, .account-menu, [data-testid='user-menu']")
    private WebElement userMenu;
    
    @FindBy(css = ".notifications, [data-testid='notifications']")
    private WebElement notificationsIcon;
    
    @FindBy(css = ".search-header, [data-testid='header-search']")
    private WebElement headerSearch;
    
    // Navigation links
    @FindBy(linkText = "Home")
    private WebElement homeLink;
    
    @FindBy(linkText = "Dashboard")
    private WebElement dashboardLink;
    
    @FindBy(linkText = "Profile")
    private WebElement profileLink;
    
    @FindBy(linkText = "Settings")
    private WebElement settingsLink;
    
    @FindBy(linkText = "Help")
    private WebElement helpLink;
    
    /**
     * Constructor
     * @param driver WebDriver instance
     */
    public HeaderPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
        logger.info("HeaderPage initialized");
    }
    
    /**
     * Checks if header is visible
     * @return true if header is displayed, false otherwise
     */
    public boolean isHeaderVisible() {
        try {
            return headerContainer.isDisplayed();
        } catch (Exception e) {
            logger.debug("Header not visible: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Clicks on the logo to go to home page
     */
    public void clickLogo() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(logo));
            logo.click();
            logger.info("Clicked on logo");
        } catch (Exception e) {
            logger.error("Failed to click logo: {}", e.getMessage());
            throw new RuntimeException("Could not click logo", e);
        }
    }
    
    /**
     * Navigates to Home page
     */
    public void navigateToHome() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(homeLink));
            homeLink.click();
            logger.info("Navigated to Home page");
        } catch (Exception e) {
            logger.error("Failed to navigate to Home page: {}", e.getMessage());
            throw new RuntimeException("Could not navigate to Home", e);
        }
    }
    
    /**
     * Navigates to Dashboard page
     */
    public void navigateToDashboard() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(dashboardLink));
            dashboardLink.click();
            logger.info("Navigated to Dashboard page");
        } catch (Exception e) {
            logger.error("Failed to navigate to Dashboard page: {}", e.getMessage());
            throw new RuntimeException("Could not navigate to Dashboard", e);
        }
    }
    
    /**
     * Navigates to Profile page
     */
    public void navigateToProfile() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(profileLink));
            profileLink.click();
            logger.info("Navigated to Profile page");
        } catch (Exception e) {
            logger.error("Failed to navigate to Profile page: {}", e.getMessage());
            throw new RuntimeException("Could not navigate to Profile", e);
        }
    }
    
    /**
     * Navigates to Settings page
     */
    public void navigateToSettings() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(settingsLink));
            settingsLink.click();
            logger.info("Navigated to Settings page");
        } catch (Exception e) {
            logger.error("Failed to navigate to Settings page: {}", e.getMessage());
            throw new RuntimeException("Could not navigate to Settings", e);
        }
    }
    
    /**
     * Clicks on notifications icon
     */
    public void clickNotifications() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(notificationsIcon));
            notificationsIcon.click();
            logger.info("Clicked on notifications");
        } catch (Exception e) {
            logger.error("Failed to click notifications: {}", e.getMessage());
            throw new RuntimeException("Could not click notifications", e);
        }
    }
    
    /**
     * Performs search from header search box
     * @param searchQuery The search term
     */
    public void performHeaderSearch(String searchQuery) {
        try {
            wait.until(ExpectedConditions.visibilityOf(headerSearch));
            headerSearch.clear();
            headerSearch.sendKeys(searchQuery);
            headerSearch.submit();
            logger.info("Performed header search with query: {}", searchQuery);
        } catch (Exception e) {
            logger.error("Failed to perform header search with query '{}': {}", searchQuery, e.getMessage());
            throw new RuntimeException("Could not perform header search", e);
        }
    }
    
    /**
     * Checks if user menu is visible
     * @return true if user menu is displayed, false otherwise
     */
    public boolean isUserMenuVisible() {
        try {
            return userMenu.isDisplayed();
        } catch (Exception e) {
            logger.debug("User menu not visible: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Clicks on user menu to open dropdown
     */
    public void clickUserMenu() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(userMenu));
            userMenu.click();
            logger.info("Clicked on user menu");
        } catch (Exception e) {
            logger.error("Failed to click user menu: {}", e.getMessage());
            throw new RuntimeException("Could not click user menu", e);
        }
    }
    
    /**
     * Checks if all main navigation links are present
     * @return true if all expected links are present, false otherwise
     */
    public boolean areNavigationLinksPresent() {
        try {
            boolean homePresent = homeLink.isDisplayed();
            boolean dashboardPresent = dashboardLink.isDisplayed();
            boolean profilePresent = profileLink.isDisplayed();
            boolean settingsPresent = settingsLink.isDisplayed();
            
            boolean allPresent = homePresent && dashboardPresent && profilePresent && settingsPresent;
            logger.info("Navigation links present check: {}", allPresent);
            return allPresent;
        } catch (Exception e) {
            logger.warn("Error checking navigation links presence: {}", e.getMessage());
            return false;
        }
    }
}