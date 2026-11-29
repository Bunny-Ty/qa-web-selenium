package core;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class AdPopup {

    private static final By CLOSE = By.xpath("//*[normalize-space(text())='Close']");
    private static final int MIN_FRAME_WIDTH = 500;

    private AdPopup() {
    }

    public static boolean isShowing(WebDriver driver) {
        return driver.getCurrentUrl().contains("#google_vignette");
    }

    public static boolean dismissIfPresent(WebDriver driver) {
        if (!isShowing(driver)) {
            return false;
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .pollingEvery(Duration.ofSeconds(1))
                    .until(d -> {
                        if (!hasWidePopupFrame(d)) {
                            return true;
                        }
                        clickClose(d);
                        return false;
                    });
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private static boolean hasWidePopupFrame(WebDriver driver) {
        try {
            return driver.findElements(By.tagName("iframe")).stream()
                    .anyMatch(f -> f.isDisplayed() && f.getSize().getWidth() >= MIN_FRAME_WIDTH);
        } catch (RuntimeException e) {
            return true;
        }
    }

    private static void clickClose(WebDriver driver) {
        try {
            for (WebElement frame : driver.findElements(By.tagName("iframe"))) {
                if (!frame.isDisplayed() || frame.getSize().getWidth() < MIN_FRAME_WIDTH) {
                    continue;
                }
                driver.switchTo().frame(frame);
                List<WebElement> close = driver.findElements(CLOSE);
                if (!close.isEmpty() && close.get(0).isDisplayed()) {
                    close.get(0).click();
                    return;
                }
                driver.switchTo().defaultContent();
            }
        } catch (RuntimeException e) {
            // the popup may change while we look at it; the next poll tries again
        } finally {
            driver.switchTo().defaultContent();
        }
    }
}