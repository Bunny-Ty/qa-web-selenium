package pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import core.AdPopup;
import core.Config;

public class SubscriptionFooter extends BasePage {

    private static final By EMAIL = By.id("susbscribe_email");
    private static final By BUTTON = By.id("subscribe");
    private static final By TITLE = By.xpath(
            "//input[@id='susbscribe_email']/ancestor::div[contains(@class,'single-widget')]//h2");
    private static final By SUCCESS = By.cssSelector("#success-subscribe .alert-success");

    private SubscriptionFooter(WebDriver driver) {
        super(driver);
    }

    public static SubscriptionFooter open(WebDriver driver, String path) {
        String url = Config.baseUrl() + path;
        SubscriptionFooter footer = new SubscriptionFooter(driver);
        for (int attempt = 1; ; attempt++) {
            driver.get(url);
            AdPopup.dismissIfPresent(driver);
            try {
                footer.wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                        .visibilityOfElementLocated(EMAIL));
                return footer;
            } catch (TimeoutException e) {
                if (!footer.siteBusy() || attempt == 3) {
                    throw new IllegalStateException("Page with the subscription area did not load. "
                            + footer.pageState() + ", attempt=" + attempt, e);
                }
            }
        }
    }

    public boolean isShown() {
        List<WebElement> email = driver.findElements(EMAIL);
        List<WebElement> button = driver.findElements(BUTTON);
        return !email.isEmpty() && email.get(0).isDisplayed()
                && !button.isEmpty() && button.get(0).isDisplayed();
    }

    public String diagnostics() {
        return pageState();
    }

    public String title() {
        return driver.findElement(TITLE).getDomProperty("textContent").trim();
    }

    public void enterEmail(String email) {
        type(EMAIL, email);
    }

    public void clickSubscribe() {
        clickCentered(BUTTON);
    }

    public String emailValue() {
        return driver.findElement(EMAIL).getDomProperty("value");
    }

    public String emailValidationMessage() {
        return driver.findElement(EMAIL).getDomProperty("validationMessage");
    }

    public String awaitSuccessMessage() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(5))
                    .pollingEvery(Duration.ofMillis(50))
                    .until(d -> {
                        try {
                            List<WebElement> found = d.findElements(SUCCESS);
                            if (!found.isEmpty() && found.get(0).isDisplayed()) {
                                String text = found.get(0).getText().trim();
                                return text.isEmpty() ? null : text;
                            }
                        } catch (StaleElementReferenceException e) {
                            // The message was replaced while reading: try again.
                        }
                        return null;
                    });
        } catch (TimeoutException e) {
            throw new IllegalStateException("Success message did not appear. " + pageState(), e);
        }
    }

    public void awaitSuccessMessageGone() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .pollingEvery(Duration.ofMillis(50))
                    .until(d -> {
                        try {
                            List<WebElement> found = d.findElements(SUCCESS);
                            return found.isEmpty() || !found.get(0).isDisplayed();
                        } catch (StaleElementReferenceException e) {
                            return false;
                        }
                    });
        } catch (TimeoutException e) {
            throw new IllegalStateException("Success message did not disappear. " + pageState(), e);
        }
    }
}