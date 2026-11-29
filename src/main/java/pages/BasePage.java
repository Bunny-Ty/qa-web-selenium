package pages;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.TimeoutException;

import core.AdPopup;
import core.Config;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected static By qa(String dataQa) {
        return By.cssSelector("[data-qa='" + dataQa + "']");
    }

    protected void clickAndWaitForUrl(By locator, String expectedUrlPart) {
        clickAndWait(locator, ExpectedConditions.urlContains(expectedUrlPart));
    }

    protected void clickAndWaitForHome(By locator) {
        String home = Config.baseUrl();
        clickAndWait(locator, d -> d.getCurrentUrl().replace("#google_vignette", "").equals(home));
    }

    protected void clickAndWaitForVisible(By locator, By expected) {
        clickAndWait(locator, d -> {
            try {
                List<WebElement> found = d.findElements(expected);
                return !found.isEmpty() && found.get(0).isDisplayed();
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });
    }

    protected void clickAndWait(By locator, ExpectedCondition<Boolean> arrived) {
        clickCentered(locator);
        try {
            wait.until(ExpectedConditions.or(arrived, ExpectedConditions.urlContains("#google_vignette")));
            AdPopup.dismissIfPresent(driver);
            wait.until(arrived);
        } catch (TimeoutException e) {
            throw new IllegalStateException("Navigation did not finish. Locator=" + locator
                    + ", URL=" + driver.getCurrentUrl()
                    + ", title=" + driver.getTitle()
                    + ", visibleIframes=" + visibleIframes() + ", siteBusy=" + siteBusy(), e);
        }
    }

    protected boolean siteBusy() {
        try {
            return driver.findElement(By.tagName("body")).getText().contains("heavy load");
        } catch (RuntimeException e) {
            return false;
        }
    }

    private int visibleIframes() {
        try {
            return (int) driver.findElements(By.tagName("iframe")).stream()
                    .filter(WebElement::isDisplayed).count();
        } catch (RuntimeException e) {
            return -1;
        }
    }

    protected void clickCentered(By locator) {
        WebElement element = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", element);
        element.click();
    }

    protected void type(By locator, String text) {
        WebElement field = driver.findElement(locator);
        field.clear();
        if (!text.isEmpty()) {
            field.sendKeys(text);
        }
    }

    public String activeFieldDataQa() {
        return (String) ((JavascriptExecutor) driver)
                .executeScript("return document.activeElement.getAttribute('data-qa')");
    }

    public String validationMessage(String dataQa) {
        return driver.findElement(qa(dataQa)).getDomProperty("validationMessage");
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String cleanUrl() {
        return URLDecoder.decode(driver.getCurrentUrl().replace("#google_vignette", ""),
                StandardCharsets.UTF_8);
    }
}