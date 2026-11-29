package pages;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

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
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(TABLE),
                ExpectedConditions.visibilityOfElementLocated(EMPTY)));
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

    private String cell(int id, String cssClass) {
        return driver.findElement(By.cssSelector("tr#product-" + id + " td." + cssClass))
                .getText().replaceAll("\\s+", " ").trim();
    }
}