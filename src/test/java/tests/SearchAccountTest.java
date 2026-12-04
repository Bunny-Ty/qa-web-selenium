package tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import pages.CartPage;
import pages.CatalogPage;
import pages.HomePage;
import pages.LoginPage;

public class SearchAccountTest extends AccountBaseTest {

    @Test(description = "TC-SEARCH-009: A product added from the search results stays in the cart after login")
    public void productAddedFromSearchStaysInCartAfterLogin() {
        registerNewAccount();
        new HomePage(driver).open().logout();
        CatalogPage page = new CatalogPage(driver).open().search("top");
        int id = page.firstCardId();
        page.addToCartFromCard(id);
        page.awaitAddedPopup();
        new LoginPage(driver).open().login(email, password);
        Assert.assertTrue(new CartPage(driver).open().hasRow(id),
                "The product added from the search results should still be in the cart after login");
    }
}