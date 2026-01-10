package com.companyname.omnitest.tests.web;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import com.companyname.omnitest.base.BaseTest;
import com.companyname.omnitest.pages.CartPage;
import com.companyname.omnitest.pages.HomePage;
import com.companyname.omnitest.pages.ProductPage;
import com.companyname.omnitest.utils.TestUtils;

public class SaradhiBookSearchTest extends BaseTest {

    @DataProvider(name = "searchKeywords")
    public Object[][] getSearchKeywords() {
        return TestUtils.getTestDataFromTxt("src/test/resources/testdata/BookSearchData.txt");
    }

    @Test(dataProvider = "searchKeywords", description = "Search, Add to Cart, Remove from Cart flow")
    public void testBookSearchAndCartFlow(String keyword) {
        // Navigate to the local application
        navigateToUrl("https://saradhibooksonline.com/");

        HomePage homePage = new HomePage(driver);
        ProductPage productPage = new ProductPage(driver);
        CartPage cartPage = new CartPage(driver);

        System.out.println("Processing Keyword: " + keyword);

        // 1. Search
        homePage.performSearch(keyword);

        // 2. Select First Product
        homePage.selectFirstProduct();

        // 3. Add to Cart
        productPage.addToCart();

        // 4. Go to Cart
        productPage.goToCart();

        // 5. Remove Item
        cartPage.removeItem();

        // 6. Go Home for next iteration (optional but good for cleanup)
        cartPage.goHome();
    }
}
