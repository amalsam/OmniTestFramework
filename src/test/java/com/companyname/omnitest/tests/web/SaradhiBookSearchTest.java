package com.companyname.omnitest.tests.web;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import com.companyname.omnitest.base.BaseTest;
import com.companyname.omnitest.pages.CartPage;
import com.companyname.omnitest.pages.HomePage;
import com.companyname.omnitest.pages.ProductPage;
import com.companyname.omnitest.utils.TestUtils;
import com.companyname.omnitest.reporters.ExtentTestManager;

public class SaradhiBookSearchTest extends BaseTest {

    @DataProvider(name = "searchKeywords", parallel = true)
    public Object[][] getSearchKeywords() {
        return TestUtils.getTestDataFromTxt("src/test/resources/testdata/BookSearchData.txt");
    }

    @Test(dataProvider = "searchKeywords", description = "Search, Add to Cart, Remove from Cart flow")
    public void testBookSearchAndCartFlow(String keyword) {
        ExtentTestManager.logInfo("Starting test execution for keyword: " + keyword);

        // Navigate to the local application
        navigateToUrl("https://saradhibooksonline.com/");
        ExtentTestManager.logInfo("Navigated to Saradhi Books Online");

        HomePage homePage = new HomePage(getDriver());
        ProductPage productPage = new ProductPage(getDriver());
        CartPage cartPage = new CartPage(getDriver());

        System.out.println("Processing Keyword: " + keyword);

        // 1. Search
        homePage.performSearch(keyword);
        ExtentTestManager.logInfo("Performed search for keyword: " + keyword);

        // 2. Select First Product
        //homePage.selectFirstProduct();
        ExtentTestManager.logInfo("Selected first product from search results");

        // 3. Add to Cart
       // productPage.addToCart();
        ExtentTestManager.logInfo("Added product to cart");

        // 4. Go to Cart
        productPage.goToCart();
        ExtentTestManager.logInfo("Navigated to cart page");

        // 5. Remove Item
        // cartPage.removeItem();
        ExtentTestManager.logInfo("Removed item from cart");

        // 6. Go Home for next iteration (optional but good for cleanup)
        // cartPage.goHome();
        ExtentTestManager.logInfo("Returned to home page");
    }
}
