package com.companyname.omnitest.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;

import java.time.Duration;

public class ProductPage {
    
    private static final Logger logger = LogManager.getLogger(ProductPage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(xpath  = "//span[contains(text(),'Add')]/ancestor::button")
    private WebElement addToCartButton;
    
    // Sometimes there are multiple buttons, we need to be careful
    // In the user recording: driver.findElement(By.cssSelector(".bg-warm-accent > span")).click();
    
    @FindBy(xpath = "//span[contains(text(),'View Cart')]/ancestor::a")
    private WebElement cartLink;
    
    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public void addToCart() {
        try {
            wait.until(ExpectedConditions.visibilityOf(addToCartButton));
            
             // Scroll into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", addToCartButton);
            Thread.sleep(500);
            
            addToCartButton.click();
            logger.info("Clicked Add to Cart");
            
            // Wait for potential toast or update
            Thread.sleep(1000); 
        } catch (Exception e) {
            logger.error("Failed to add to cart: {}", e.getMessage());
            throw new RuntimeException("Add to cart failed", e);
        }
    }
    
    public void goToCart() {
        try {
            // Need to find the cart icon/link. Usually in header.
            // Re-finding it here to avoid stale elements if page refreshed
            //WebElement link = driver.findElement(cartLink);
            cartLink.click();
            logger.info("Navigated to Cart");
        } catch (Exception e) {
            logger.error("Failed to go to cart: {}", e.getMessage());
            throw new RuntimeException("Navigation to cart failed", e);
        }
    }
}
