package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.TimeoutException;

import core.AdPopup;
import core.Config;

public class ProductDetailsPage extends BasePage {

    private static final By INFO = By.cssSelector(".product-information");
    private static final By ALERT = By.cssSelector("div.alert-success span");
    private static final By SUBMIT = By.id("button-review");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public ProductDetailsPage open(int id) {
        String url = Config.baseUrl() + "product_details/" + id;
        for (int attempt = 1; ; attempt++) {
            driver.get(url);
            AdPopup.dismissIfPresent(driver);
            try {
                return waitUntilOpen();
            } catch (TimeoutException e) {
                if (!siteBusy() || attempt == 3) {
                    throw new IllegalStateException("Product details did not load. URL=" + driver.getCurrentUrl()
                            + ", title=" + driver.getTitle() + ", attempt=" + attempt
                            + ", siteBusy=" + siteBusy(), e);
                }
            }
        }
    }

    public ProductDetailsPage waitUntilOpen() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(INFO));
        return this;
    }

    public String name() {
        return driver.findElement(By.cssSelector(".product-information h2")).getText().trim();
    }

    public String price() {
        return driver.findElement(By.cssSelector(".product-information span > span")).getText().trim();
    }

    public String infoLine(String label) {
        return driver.findElement(By.xpath("//div[contains(@class,'product-information')]//p[contains(.,'"
                + label + "')]")).getText().replaceAll("\\s+", " ").trim();
    }

    public boolean hasQuantityField() {
        return !driver.findElements(By.id("quantity")).isEmpty()
                && driver.findElement(By.id("quantity")).isDisplayed();
    }

    public boolean hasAddToCartButton() {
        return !driver.findElements(By.cssSelector("button.cart")).isEmpty()
                && driver.findElement(By.cssSelector("button.cart")).isDisplayed();
    }

    public void fillReview(String name, String email, String text) {
        type(By.id("name"), name);
        type(By.id("email"), email);
        type(By.id("review"), text);
    }

    public void submitReview() {
        clickCentered(SUBMIT);
        AdPopup.dismissIfPresent(driver);
    }

    public void setQuantity(String quantity) {
        type(By.id("quantity"), quantity);
    }

    public ProductDetailsPage addToCart() {
        clickCentered(By.cssSelector("button.cart"));
        AdPopup.dismissIfPresent(driver);
        return this;
    }

    public boolean isAddedPopupShown() {
        return driver.findElement(By.cssSelector("#cartModal .modal-title")).isDisplayed();
    }

    public void continueShopping() {
        clickCentered(By.xpath("//*[@id='cartModal']//*[normalize-space(text())='Continue Shopping']"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("cartModal")));
    }

    public CartPage viewCartFromPopup() {
        clickAndWaitForUrl(By.cssSelector("#cartModal a[href='/view_cart']"), "/view_cart");
        return new CartPage(driver).waitUntilLoaded();
    }

    public String focusedFieldId() {
        return (String) ((JavascriptExecutor) driver).executeScript("return document.activeElement.id");
    }

    public String fieldMessage(String id) {
        return driver.findElement(By.id(id)).getDomProperty("validationMessage");
    }

    public String fieldValue(String id) {
        return driver.findElement(By.id(id)).getDomProperty("value");
    }

    public boolean thanksShown() {
        return driver.findElement(ALERT).isDisplayed();
    }

    public String awaitThanks() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(ALERT));
        return driver.findElement(ALERT).getText().replaceAll("\\s+", " ").trim();
    }

    public void awaitThanksGone() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(ALERT));
    }
}