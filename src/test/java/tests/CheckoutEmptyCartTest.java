package tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import pages.CartPage;

public class CheckoutEmptyCartTest extends AccountBaseTest {

    @Test(description = "TC-CHECKOUT-009")
    public void proceedToCheckoutIsNotShownWhenCartIsEmpty() {
        registerNewAccount();
        CartPage cart = new CartPage(driver).open();
        Assert.assertEquals(cart.rowCount(), 0);
        Assert.assertTrue(cart.emptyMessage().contains("Cart is empty! Click here to buy products."),
                "empty message was: " + cart.emptyMessage());
        Assert.assertFalse(cart.hasProceedToCheckoutButton());
    }
}