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
import org.openqa.selenium.ElementClickInterceptedException;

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

    protected String pageState() {
        try {
            String body = driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").trim();
            return "URL=" + driver.getCurrentUrl() + ", title=" + driver.getTitle()
                    + ", visibleIframes=" + visibleIframes() + ", siteBusy=" + siteBusy()
                    + ", body=" + body.substring(0, Math.min(150, body.length()));
        } catch (RuntimeException e) {
            return "page state unavailable: " + e.getClass().getSimpleName();
        }
    }

    protected WebElement awaitVisible(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw new IllegalStateException("Element did not become visible. Locator=" + locator
                    + ", URL=" + driver.getCurrentUrl()
                    + ", title=" + driver.getTitle()
                    + ", visibleIframes=" + visibleIframes() + ", siteBusy=" + siteBusy(), e);
        }
    }

    public String awaitAddedPopup() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#cartModal .modal-title")));
        } catch (TimeoutException e) {
            List<WebElement> modal = driver.findElements(By.id("cartModal"));
            throw new IllegalStateException("Added popup did not appear. URL=" + driver.getCurrentUrl()
                    + ", modalPresent=" + !modal.isEmpty()
                    + ", modalDisplayed=" + (!modal.isEmpty() && modal.get(0).isDisplayed())
                    + ", visibleIframes=" + visibleIframes() + ", siteBusy=" + siteBusy(), e);
        }
        return driver.findElement(By.id("cartModal")).getText().replaceAll("\\s+", " ").trim();
    }


    public void continueShopping() {
        clickCentered(By.xpath("//*[@id='cartModal']//*[normalize-space(text())='Continue Shopping']"));
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated(By.id("cartModal")));
    }

    protected void clickCentered(By locator) {
        clickCentered(() -> driver.findElement(locator), String.valueOf(locator));
    }

    protected void clickCentered(java.util.function.Supplier<WebElement> finder, String description) {
        for (int attempt = 1; ; attempt++) {
            WebElement element = finder.get();
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", element);
            awaitNotCovered(element);
            try {
                element.click();
                return;
            } catch (ElementClickInterceptedException e) {
                if (attempt == 3) {
                    throw new IllegalStateException("Click intercepted. Locator=" + description
                            + ", attempt=" + attempt + ", blocker=" + describeBlocker(element), e);
                }
                AdPopup.dismissIfPresent(driver);
                hideCoveringAd(element);
            }
        }
    }

    private void awaitNotCovered(WebElement element) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .pollingEvery(Duration.ofMillis(200))
                    .until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                            "var t=arguments[0],b=t.getBoundingClientRect();"
                                    + "var e=document.elementFromPoint(b.left+b.width/2,b.top+b.height/2);"
                                    + "return !!e && (e===t || t.contains(e));", element)));
        } catch (TimeoutException e) {
            // Still covered after 5 s: hide the covering ad if that is what it is, then click anyway
            // so the existing diagnostics report any other blocker.
            hideCoveringAd(element);
        }
    }

    private boolean hideCoveringAd(WebElement element) {
        try {
            Object hidden = ((JavascriptExecutor) driver).executeScript(
                    "var t=arguments[0],b=t.getBoundingClientRect();"
                            + "var e=document.elementFromPoint(b.left+b.width/2,b.top+b.height/2);"
                            + "if(!e||e===t||t.contains(e)||e.tagName!=='IFRAME')return null;"
                            + "var ad=e.id.indexOf('aswift')===0||e.id.indexOf('google_ads')===0"
                            + "||e.title==='Advertisement';"
                            + "if(!ad)return null;"
                            + "var box=(e.parentElement&&/_host$/.test(e.parentElement.id))?e.parentElement:e;"
                            + "box.style.setProperty('display','none','important');"
                            + "return box.tagName+'#'+box.id;", element);
            if (hidden != null) {
                System.out.println("ADHIDE hid the ad that covered the click target: " + hidden);
                return true;
            }
        } catch (RuntimeException e) {
            // the element or the page changed while we looked; the click attempt reports the real state
        }
        return false;
    }

    private String describeBlocker(WebElement element) {
        try {
            Object r = ((JavascriptExecutor) driver).executeScript(
                    "var b=arguments[0].getBoundingClientRect();"
                            + "var x=b.left+b.width/2,y=b.top+b.height/2;"
                            + "var e=document.elementFromPoint(x,y);"
                            + "if(!e)return 'none at '+Math.round(x)+','+Math.round(y);"
                            + "var r=e.getBoundingClientRect();"
                            + "var p=e.parentElement;"
                            + "return e.tagName+' id='+e.id+' class='+e.className"
                            + "+' size='+Math.round(r.width)+'x'+Math.round(r.height)"
                            + "+' pos='+Math.round(r.left)+','+Math.round(r.top)"
                            + "+' text='+(e.innerText||'').substring(0,60).replace(/\\s+/g,' ')"
                            + "+' parent='+(p?p.tagName+'#'+p.id+'.'+p.className:'')"
                            + "+' point='+Math.round(x)+','+Math.round(y);", element);
            return String.valueOf(r);
        } catch (RuntimeException ex) {
            return "unknown: " + ex.getClass().getSimpleName();
        }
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


    public void clickHeaderItem(String href) {
        By item = By.cssSelector("ul.navbar-nav a[href='" + href + "']");
        if (href.equals("/")) {
            clickAndWaitForHome(item);
        } else {
            clickAndWaitForUrl(item, href);
        }
    }

    public List<String> headerHrefs() {
        return driver.findElements(By.cssSelector("ul.navbar-nav a")).stream()
                .map(a -> a.getDomAttribute("href")).toList();
    }

    public String headerColor(String href) {
        WebElement item = driver.findElement(By.cssSelector("ul.navbar-nav a[href='" + href + "']"));
        return String.valueOf(((JavascriptExecutor) driver).executeScript(
                "return getComputedStyle(arguments[0]).color;", item));
    }

    public void clickLogo() {
        clickAndWaitForHome(By.cssSelector(".logo a"));
    }
}