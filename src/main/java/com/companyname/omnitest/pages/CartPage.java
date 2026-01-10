package com.companyname.omnitest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.time.Duration;
import java.util.List;

public class CartPage {
    
    private static final Logger logger = LogManager.getLogger(CartPage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(css = "button.text-red-500, button[aria-label='Remove']")
    private List<WebElement> removeButtons;
    
    @FindBy(linkText = "Home")
    private WebElement homeLink;
    
    @FindBy(css = ".container a[href='/']")
    private WebElement logoLink;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public void removeItem() {
        try {
            if (!removeButtons.isEmpty()) {
				WebElement btn = driver.findElement(
						 By.cssSelector("button.text-red-500, button[aria-label='Remove']")
						);
                wait.until(ExpectedConditions.elementToBeClickable(btn));
                btn.click();
                logger.info("Clicked remove item from cart");
                Thread.sleep(1000); // Wait for update
            } else {
                logger.warn("No remove buttons found. Cart might be empty.");
            }
        } catch (Exception e) {
            logger.error("Failed to remove item: {}", e.getMessage());
        }
    }
    
    public void goHome() {
        try {
            // Try explicit Home link first, then logo
            try {
                if (homeLink.isDisplayed()) {
                    homeLink.click();
                    return;
                }
            } catch (Exception ignore) {}
            
            logoLink.click();
            logger.info("Navigated back to Home");
        } catch (Exception e) {
             logger.error("Failed to go home: {}", e.getMessage());
             throw new RuntimeException("Could not navigate home", e);
        }
    }
}
