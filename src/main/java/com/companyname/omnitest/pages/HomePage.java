package com.companyname.omnitest.pages;

import org.openqa.selenium.Keys;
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
    @FindBy(css = "h2")
    private WebElement welcomeMessage;
    
    // Using a more generic selector for nav since the specific one was complex, 
    // but the test primarily needs to ensure the page loaded.
    // The browser subagent found: button:contains("Categories")
    // We can use an XPath for text content or the class if stable. 
    // Let's use the class for 'Categories' button if unique enough or just a general nav check.
    // Inspector said: button.flex.items-center.gap-1
    @FindBy(css = "nav, .container nav, header button") 
    private WebElement navigationMenu;
    
    @FindBy(css = "input[placeholder='Search books...']")
    private WebElement searchBox;
    
    @FindBy(xpath = "//input[@placeholder='Search books...']/parent::div/button")
    private WebElement searchButton;

    
    @FindBy(css = ".dashboard-link, [data-testid='dashboard']")
    private WebElement dashboardLink;
    
    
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
            searchBox.sendKeys(Keys.ENTER);
            // searchBox.submit(); // Sometimes submit() doesn't work well with React/modern forms
           // searchButton.click();
            logger.info("Performed search with query: {}", searchQuery);
        } catch (Exception e) {
            logger.error("Failed to perform search with query '{}': {}", searchQuery, e.getMessage());
            throw new RuntimeException("Could not perform search", e);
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
    /**
     * Clicks on the first product in the search results
     */
    public void selectFirstProduct() {
        try {
            // Wait for results to appear
            wait.until(ExpectedConditions.visibilityOfElementLocated(org.openqa.selenium.By.xpath("//a/div[2]/h3")));
            
            // Find the first product card's title or image and click it
            // Based on the user provided selenium test: .rounded-2xl:nth-child(1) .p-3 > .text-sm
            // Let's use a generic selector for the first item in the grid
            WebElement firstProduct = driver.findElement(org.openqa.selenium.By.xpath("//a/div[2]/h3"));
            
            // Scroll into view
         //   ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", firstProduct);
           
            // Small wait after scroll
            Thread.sleep(500);
            
            firstProduct.click();
            logger.info("Clicked on the first product");
        } catch (Exception e) {
            logger.error("Failed to select first product: {}", e.getMessage());
            throw new RuntimeException("Could not select first product", e);
        }
    }
}