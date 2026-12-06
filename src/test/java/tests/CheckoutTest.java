package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import pages.CartPage;
import pages.CatalogPage;
import pages.CheckoutPage;
import pages.PaymentPage;
import org.testng.annotations.DataProvider;

public class CheckoutTest extends AccountBaseTest {

    private static final String COMMENT_100 = "0123456789".repeat(10);

    private CheckoutPage checkout;

    @BeforeMethod(dependsOnMethods = "prepareCredentials")
    public void loginAndOpenCheckout() {
        registerNewAccount();
        new CatalogPage(driver).open().addToCartFromCard(1).continueShopping();
        new CartPage(driver).open();
        checkout = new CheckoutPage(driver).proceedFromCart();
    }

    @Test(description = "TC-CHECKOUT-001")
    public void checkoutPageShowsAddressesOrderAndTotal() {
        Assert.assertEquals(checkout.cleanUrl(), "https://automationexercise.com/checkout");
        Assert.assertEquals(checkout.breadcrumb(), "Home Checkout");
        Assert.assertTrue(checkout.deliveryAddress().toLowerCase().contains("your delivery address"));
        Assert.assertTrue(checkout.billingAddress().toLowerCase().contains("your billing address"));
        Assert.assertEquals(checkout.rowCount(), 1);
        Assert.assertTrue(checkout.rowText(1).contains("Blue Top"));
        Assert.assertEquals(checkout.totalAmount(), 500);
        Assert.assertTrue(checkout.commentIntro().contains(
                "If you would like to add a comment about your order, please write it in the field below."));
        Assert.assertTrue(checkout.hasPlaceOrderButton());
    }

    @Test(description = "TC-CHECKOUT-002")
    public void addressesMatchRegistrationData() {
        String delivery = checkout.deliveryAddress();
        String billing = checkout.billingAddress();
        for (String part : new String[] {"Test User", "123 Test Street", "123456", "Singapore", "123456789"}) {
            Assert.assertTrue(delivery.contains(part), "delivery address misses: " + part + " in " + delivery);
            Assert.assertTrue(billing.contains(part), "billing address misses: " + part + " in " + billing);
        }
    }

    @Test(description = "TC-CHECKOUT-003")
    public void commentFieldAcceptsText() {
        checkout.enterComment(COMMENT_100);
        Assert.assertEquals(checkout.commentValue(), COMMENT_100);
    }

    @Test(description = "TC-CHECKOUT-004")
    public void placeOrderOpensPaymentPage() {
        checkout.placeOrder();
        PaymentPage payment = new PaymentPage(driver).waitUntilLoaded();
        Assert.assertEquals(payment.cleanUrl(), "https://automationexercise.com/payment");
        Assert.assertTrue(payment.hasAllCardFields());
    }

    @DataProvider(name = "missingFields")
    public Object[][] missingFields() {
        return new Object[][] {
                {0, "name-on-card"},
                {1, "card-number"},
                {2, "cvc"},
                {3, "expiry-month"}
        };
    }

    @Test(description = "TC-CHECKOUT-005", dataProvider = "missingFields")
    public void paymentIsBlockedWhenAFieldIsEmpty(int filled, String expectedField) {
        checkout.placeOrder();
        PaymentPage payment = new PaymentPage(driver).waitUntilLoaded();
        if (filled >= 1) {
            payment.fillName("Test User");
        }
        if (filled >= 2) {
            payment.fillNumber("1111 2222 3333 4444");
        }
        if (filled >= 3) {
            payment.fillCvc("311");
        }
        payment.clickPay();
        Assert.assertEquals(payment.cleanUrl(), "https://automationexercise.com/payment");
        Assert.assertFalse(payment.fieldValidationMessage(expectedField).isEmpty(),
                "no validation bubble on " + expectedField);
    }

    @Test(description = "TC-CHECKOUT-006")
    public void orderWithFakeCardIsPlaced() {
        int total = checkout.totalAmount();
        checkout.placeOrder();
        PaymentPage payment = new PaymentPage(driver).waitUntilLoaded();
        payment.fillCard("Test User", "1111 2222 3333 4444", "311", "03", "2030").pay();
        Assert.assertTrue(payment.cleanUrl().contains("https://automationexercise.com/payment_done/"));
        Assert.assertEquals(payment.orderNumberFromUrl(), total);
        Assert.assertEquals(payment.orderPlacedTitle().toLowerCase(), "order placed!");
        Assert.assertTrue(payment.confirmationText().contains("Congratulations! Your order has been confirmed!"));
    }
}