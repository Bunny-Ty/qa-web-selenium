package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

import core.AdPopup;

public class CheckoutPage extends BasePage {

    private static final By BREADCRUMB = By.cssSelector(".breadcrumb");
    private static final By DELIVERY = By.id("address_delivery");
    private static final By BILLING = By.id("address_invoice");
    private static final By ROWS = By.cssSelector("#cart_info tr[id^='product-']");
    private static final By TOTALS = By.cssSelector(".cart_total_price");
    private static final By COMMENT = By.cssSelector("textarea[name='message']");
    private static final By PLACE_ORDER = By.cssSelector("a[href='/payment']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage proceedFromCart() {
        clickAndWaitForUrl(By.cssSelector("a.check_out"), "/checkout");
        AdPopup.dismissIfPresent(driver);
        awaitVisible(DELIVERY);
        return this;
    }

    public String breadcrumb() {
        return text(BREADCRUMB);
    }

    public String deliveryAddress() {
        return text(DELIVERY);
    }

    public String billingAddress() {
        return text(BILLING);
    }

    public int rowCount() {
        return driver.findElements(ROWS).size();
    }

    public String rowText(int id) {
        return text(By.id("product-" + id));
    }

    // Unverified: with one product both .cart_total_price elements show the same amount,
    // so "the last one is Total Amount" is an assumption.
    public int totalAmount() {
        List<WebElement> totals = driver.findElements(TOTALS);
        return CartPage.amount(totals.get(totals.size() - 1).getText());
    }

    public String commentIntro() {
        return text(By.xpath("//*[contains(text(),'If you would like to add a comment')]"));
    }

    public CheckoutPage enterComment(String comment) {
        type(COMMENT, comment);
        return this;
    }

    public String commentValue() {
        return driver.findElement(COMMENT).getDomProperty("value");
    }

    public boolean hasPlaceOrderButton() {
        return !driver.findElements(PLACE_ORDER).isEmpty();
    }

    public void placeOrder() {
        clickAndWaitForUrl(PLACE_ORDER, "/payment");
    }

    private String text(By locator) {
        return awaitVisible(locator).getText().replaceAll("\\s+", " ").trim();
    }
}