package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductDetailsPage extends BasePage {

    private static final By INFO = By.cssSelector(".product-information");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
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
}