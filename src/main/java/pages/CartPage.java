package pages;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.TimeoutException;

import core.AdPopup;
import core.Config;

public class CartPage extends BasePage {

    private static final By TABLE = By.id("cart_info_table");
    private static final By EMPTY = By.id("empty_cart");
    private static final By ROWS = By.cssSelector("tr[id^='product-']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        driver.get(Config.baseUrl() + "view_cart");
        AdPopup.dismissIfPresent(driver);
        return waitUntilLoaded();
    }

    public CartPage reload() {
        driver.navigate().refresh();
        AdPopup.dismissIfPresent(driver);
        return waitUntilLoaded();
    }

    public CartPage waitUntilLoaded() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(TABLE),
                    ExpectedConditions.visibilityOfElementLocated(EMPTY)));
        } catch (TimeoutException e) {
            throw new IllegalStateException("Cart page did not load. URL=" + driver.getCurrentUrl()
                    + ", title=" + driver.getTitle() + ", siteBusy=" + siteBusy(), e);
        }
        return this;
    }

    public int rowCount() {
        return driver.findElements(ROWS).size();
    }

    public List<String> headers() {
        return driver.findElements(By.cssSelector("#cart_info_table thead td")).stream()
                .map(WebElement::getText).map(String::trim).filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    public String description(int id) {
        return cell(id, "cart_description");
    }

    public String price(int id) {
        return cell(id, "cart_price");
    }

    public String quantity(int id) {
        return cell(id, "cart_quantity");
    }

    public String total(int id) {
        return cell(id, "cart_total");
    }

    public static int amount(String text) {
        return Integer.parseInt(text.replaceAll("\\D", ""));
    }

    public boolean hasRow(int id) {
        return !driver.findElements(By.id("product-" + id)).isEmpty();
    }

    public void remove(int id) {
        clickCentered(By.cssSelector("tr#product-" + id + " a.cart_quantity_delete"));
        AdPopup.dismissIfPresent(driver);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("product-" + id)));
    }

    public String emptyMessage() {
        return driver.findElement(EMPTY).getText().replaceAll("\\s+", " ").trim();
    }

    public void clickHereInEmptyMessage() {
        clickAndWaitForUrl(By.cssSelector("#empty_cart a[href='/products']"), "/products");
    }

    public boolean isHereLinkShown() {
        return driver.findElement(By.cssSelector("#empty_cart a[href='/products']")).isDisplayed();
    }

    public void proceedToCheckout() {
        clickCentered(By.cssSelector("a.check_out"));
        AdPopup.dismissIfPresent(driver);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#checkoutModal .modal-title")));
    }

    public boolean hasProceedToCheckoutButton() {
        return !driver.findElements(By.cssSelector("a.check_out")).isEmpty();
    }

    public boolean isCheckoutPopupShown() {
        return !driver.findElements(By.id("checkoutModal")).isEmpty()
                && driver.findElement(By.id("checkoutModal")).isDisplayed();
    }

    public String checkoutPopupTitle() {
        return driver.findElement(By.cssSelector("#checkoutModal .modal-title")).getText().trim();
    }

    public String checkoutPopupText() {
        return driver.findElement(By.id("checkoutModal")).getText().replaceAll("\\s+", " ").trim();
    }

    public void clickRegisterLoginInPopup() {
        clickAndWaitForUrl(By.cssSelector("#checkoutModal a[href='/login']"), "/login");
    }

    public void clickContinueOnCart() {
        clickCentered(By.cssSelector("#checkoutModal .close-checkout-modal"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("checkoutModal")));
    }

    private String cell(int id, String cssClass) {
        return driver.findElement(By.cssSelector("tr#product-" + id + " td." + cssClass))
                .getText().replaceAll("\\s+", " ").trim();
    }
}