package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import core.CatalogData;
import pages.CartPage;
import pages.ProductDetailsPage;
import pages.CatalogPage;
import pages.HomePage;

public class CartTest extends BaseTest {

    private ProductDetailsPage addProduct(int id, String quantity) {
        ProductDetailsPage page = new ProductDetailsPage(driver).open(id);
        page.setQuantity(quantity);
        page.addToCart();
        String popup = page.awaitAddedPopup();
        Assert.assertTrue(popup.contains("Added!") && popup.contains("Your product has been added to cart."),
                "Popup: " + popup);
        return page;
    }

    @DataProvider(name = "largeQuantities")
    public Object[][] largeQuantities() {
        return new Object[][] {{"100"}, {"1000"}};
    }

    @Test(dataProvider = "largeQuantities",
            description = "TC-PROD-012: Large quantities are added to the cart with the right total")
    public void largeQuantityHasRightTotal(String quantity) {
        int id = CatalogData.BLUE_TOP_ID;
        addProduct(id, quantity);
        CartPage cart = new CartPage(driver).open();
        Assert.assertEquals(cart.rowCount(), 1);
        Assert.assertEquals(cart.quantity(id), quantity);
        Assert.assertEquals(CartPage.amount(cart.total(id)),
                CartPage.amount(cart.price(id)) * Integer.parseInt(quantity));
    }

    @Test(description = "TC-PROD-013: Adding the same product twice adds to the quantity")
    public void sameProductTwiceAddsToQuantity() {
        int id = CatalogData.BLUE_TOP_ID;
        ProductDetailsPage page = addProduct(id, "1");
        page.continueShopping();
        page.setQuantity("2");
        page.addToCart();
        page.awaitAddedPopup();
        CartPage cart = new CartPage(driver).open();
        Assert.assertEquals(cart.rowCount(), 1, "There should be one row");
        Assert.assertEquals(cart.quantity(id), "3");
        Assert.assertEquals(CartPage.amount(cart.total(id)), CartPage.amount(cart.price(id)) * 3);
    }

    @Test(description = "TC-PROD-014: The popup buttons View Cart and Continue Shopping work")
    public void popupButtonsWork() {
        int id = CatalogData.BLUE_TOP_ID;
        ProductDetailsPage page = addProduct(id, "1");
        page.continueShopping();
        Assert.assertFalse(page.isAddedPopupShown(), "The popup should be closed");
        Assert.assertTrue(page.cleanUrl().contains("/product_details/" + id), "Unexpected URL: " + page.cleanUrl());
        page.addToCart();
        page.awaitAddedPopup();
        page.viewCartFromPopup();
        Assert.assertTrue(page.cleanUrl().endsWith("/view_cart"), "Unexpected URL: " + page.cleanUrl());
    }

    @Test(description = "TC-PROD-015: Add to cart with an empty quantity adds nothing")
    public void emptyQuantityAddsNothing() {
        ProductDetailsPage page = new ProductDetailsPage(driver).open(CatalogData.BLUE_TOP_ID);
        page.setQuantity("");
        page.addToCart();
        Assert.assertFalse(page.isAddedPopupShown(), "The popup should not be shown");
        Assert.assertEquals(new CartPage(driver).open().rowCount(), 0, "The cart should be empty");
    }

    @Test(description = "TC-CART-002: One product in the cart shows the right price, quantity and total")
    public void oneProductShowsPriceQuantityAndTotal() {
        Object[] product = CatalogData.PRODUCTS[0];
        int id = (int) product[0];
        CartPage cart = addProduct(id, "1").viewCartFromPopup();
        Assert.assertEquals(cart.headers(), java.util.List.of("Item", "Description", "Price", "Quantity", "Total"));
        Assert.assertEquals(cart.rowCount(), 1);
        Assert.assertTrue(cart.description(id).contains((String) product[1]), cart.description(id));
        Assert.assertTrue(cart.description(id).contains((String) product[3]), cart.description(id));
        Assert.assertEquals(cart.price(id), product[2]);
        Assert.assertEquals(cart.quantity(id), "1");
        Assert.assertEquals(cart.total(id), product[2]);
    }

    @Test(description = "TC-CART-003: Several products in the cart show the right total for each row")
    public void severalProductsShowRightTotals() {
        int[][] items = {{1, 2}, {21, 1}, {38, 3}};
        for (int[] item : items) {
            addProduct(item[0], String.valueOf(item[1]));
        }
        CartPage cart = new CartPage(driver).open();
        Assert.assertEquals(cart.rowCount(), 3);
        for (int[] item : items) {
            Assert.assertEquals(cart.quantity(item[0]), String.valueOf(item[1]), "Quantity of " + item[0]);
            Assert.assertEquals(CartPage.amount(cart.total(item[0])),
                    CartPage.amount(cart.price(item[0])) * item[1], "Total of " + item[0]);
        }
    }

    @Test(description = "TC-CART-009: The cart is kept after the page is reloaded")
    public void cartIsKeptAfterReload() {
        int id = CatalogData.BLUE_TOP_ID;
        addProduct(id, "2");
        CartPage cart = new CartPage(driver).open();
        String quantity = cart.quantity(id);
        String total = cart.total(id);
        cart.reload();
        Assert.assertEquals(cart.rowCount(), 1);
        Assert.assertEquals(cart.quantity(id), quantity);
        Assert.assertEquals(cart.total(id), total);
    }

    @DataProvider(name = "listPages")
    public Object[][] listPages() {
        return new Object[][] {{"products"}, {"brand_products/Polo"}, {"category_products/2"}};
    }

    @Test(dataProvider = "listPages",
            description = "TC-PROD-007: Add to cart from a product list shows the confirmation popup")
    public void addToCartFromListShowsPopup(String path) {
        int id = CatalogData.BLUE_TOP_ID;
        CatalogPage page = new CatalogPage(driver).openPath(path);
        page.addToCartFromCard(id);
        String popup = page.awaitAddedPopup();
        Assert.assertTrue(popup.contains("Added!") && popup.contains("Your product has been added to cart.")
                && popup.contains("View Cart") && popup.contains("Continue Shopping"), "Popup: " + popup);
        Assert.assertTrue(new CartPage(driver).open().hasRow(id), "The product should be in the cart");
    }

    @Test(description = "TC-PROD-008: Add to cart from Recommended items on the home page")
    public void addToCartFromRecommendedItems() {
        HomePage home = new HomePage(driver).open();
        int id = home.addRecommendedToCart();
        String popup = home.awaitAddedPopup();
        Assert.assertTrue(popup.contains("Added!") && popup.contains("Your product has been added to cart.")
                && popup.contains("View Cart") && popup.contains("Continue Shopping"), "Popup: " + popup);
        Assert.assertTrue(new CartPage(driver).open().hasRow(id), "Product " + id + " should be in the cart");
    }

    @Test(description = "TC-CART-001: An empty cart shows a message and a link to the products")
    public void emptyCartShowsMessageAndLink() {
        CartPage cart = new CartPage(driver).open();
        Assert.assertTrue(cart.emptyMessage().contains("Cart is empty! Click here to buy products."),
                "Message: " + cart.emptyMessage());
        Assert.assertTrue(cart.isHereLinkShown(), "The word here should be a link");
        cart.clickHereInEmptyMessage();
        Assert.assertEquals(cart.cleanUrl(), core.Config.baseUrl() + "products");
    }

    @Test(description = "TC-CART-007: Remove one product from the cart")
    public void removeOneProduct() {
        addProduct(1, "1");
        addProduct(21, "1");
        CartPage cart = new CartPage(driver).open();
        Assert.assertEquals(cart.rowCount(), 2);
        cart.remove(1);
        Assert.assertFalse(cart.hasRow(1), "The removed row should be gone");
        Assert.assertTrue(cart.hasRow(21), "The other row should stay");
    }

    @Test(description = "TC-CART-008: Removing the last product shows the empty cart message")
    public void removingLastProductShowsEmptyMessage() {
        addProduct(1, "1");
        CartPage cart = new CartPage(driver).open();
        cart.remove(1);
        Assert.assertTrue(cart.emptyMessage().contains("Cart is empty! Click here to buy products."),
                "Message: " + cart.emptyMessage());
    }

    private CartPage openCartWithOneProduct() {
        addProduct(1, "1");
        return new CartPage(driver).open();
    }

    @Test(description = "TC-CART-011: Proceed To Checkout while logged out shows a login prompt")
    public void checkoutWhileLoggedOutShowsLoginPrompt() {
        CartPage cart = openCartWithOneProduct();
        cart.proceedToCheckout();
        Assert.assertTrue(cart.isCheckoutPopupShown(), "The Checkout popup should be shown");
        Assert.assertEquals(cart.checkoutPopupTitle(), "Checkout");
        String text = cart.checkoutPopupText();
        Assert.assertTrue(text.contains("Register / Login account to proceed on checkout."), "Popup: " + text);
        Assert.assertTrue(text.contains("Continue On Cart"), "Popup: " + text);
    }

    @Test(description = "TC-CART-012: The Register / Login link in the prompt opens the login page")
    public void registerLoginLinkInPromptOpensLoginPage() {
        CartPage cart = openCartWithOneProduct();
        cart.proceedToCheckout();
        cart.clickRegisterLoginInPopup();
        Assert.assertEquals(cart.cleanUrl(), core.Config.baseUrl() + "login");
    }

    @Test(description = "TC-CART-013: Continue On Cart closes the prompt and stays on the cart")
    public void continueOnCartClosesPrompt() {
        CartPage cart = openCartWithOneProduct();
        cart.proceedToCheckout();
        cart.clickContinueOnCart();
        Assert.assertFalse(cart.isCheckoutPopupShown(), "The popup should be closed");
        Assert.assertTrue(cart.cleanUrl().endsWith("/view_cart"), "Unexpected URL: " + cart.cleanUrl());
        Assert.assertEquals(cart.rowCount(), 1, "The cart should keep its product");
    }
}