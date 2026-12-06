package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.interactions.Actions;

import core.AdPopup;
import core.Config;

public class CatalogPage extends BasePage {

    private static final By CARD_LINKS = By.cssSelector("a[href^='/product_details/']");
    private static final By BRAND_NUMBERS = By.cssSelector(".brands-name a span.pull-right");
    private static final By BREADCRUMB_ACTIVE = By.cssSelector(".breadcrumb li.active");
    private static final By BREADCRUMB_LINKS = By.cssSelector(".breadcrumb li a");
    private static final By LOAD_MORE = By.xpath("//*[self::a or self::button]"
            + "[contains(translate(normalize-space(.),'LOADMORE','loadmore'),'load more')]");
    private static final By PAGE_NUMBERS = By.cssSelector(".pagination");

    private static final By SEARCH_FIELD = By.id("search_product");
    private static final By SEARCH_BUTTON = By.id("submit_search");
    private static final By SECTION_TITLE = By.cssSelector("h2.title.text-center");
    private static final By PRODUCT_NAMES = By.cssSelector(".productinfo p");

    public CatalogPage(WebDriver driver) {
        super(driver);
    }

    public CatalogPage open() {
        return openPath("products");
    }

    public CatalogPage openPath(String path) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                driver.get(Config.baseUrl() + path);
            } catch (TimeoutException e) {
                if (attempt == 3) {
                    throw new IllegalStateException("Page did not finish loading. Path=" + path
                            + ", attempt=" + attempt + ", siteBusy=" + siteBusy(), e);
                }
                continue;
            }
            AdPopup.dismissIfPresent(driver);
            try {
                wait.until(ExpectedConditions.presenceOfElementLocated(CARD_LINKS));
                return this;
            } catch (TimeoutException e) {
                if (!siteBusy() || attempt == 3) {
                    throw new IllegalStateException("Product list did not load. URL="
                            + driver.getCurrentUrl() + ", attempt=" + attempt
                            + ", siteBusy=" + siteBusy(), e);
                }
            }
        }
        return this;
    }

    public int cardCount() {
        return driver.findElements(CARD_LINKS).size();
    }

    public int sumOfBrandNumbers() {
        return driver.findElements(BRAND_NUMBERS).stream().mapToInt(e -> number(e.getText())).sum();
    }

    public int brandNumber(String brand) {
        return number(driver.findElement(brandLink(brand)).findElement(By.cssSelector("span.pull-right")).getText());
    }

    public CatalogPage openBrand(String brand) {
        WebElement old = driver.findElement(CARD_LINKS);
        clickAndWait(brandLink(brand), d -> cleanUrl().endsWith("/brand_products/" + brand));
        return awaitNewPage(old);
    }

    public CatalogPage openCategory(String group, int id) {
        By subCategory = By.cssSelector("a[href='/category_products/" + id + "']");
        WebElement old = driver.findElement(CARD_LINKS);
        clickCentered(By.cssSelector("a[href='#" + group + "']"));
        AdPopup.dismissIfPresent(driver);
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(subCategory));
        } catch (TimeoutException e) {
            throw new IllegalStateException("Category group " + group + " did not open. URL="
                    + driver.getCurrentUrl() + ", panelClass="
                    + driver.findElement(By.id(group)).getDomAttribute("class")
                    + ", readyState="
                    + ((JavascriptExecutor) driver).executeScript("return document.readyState"), e);
        }
        clickAndWaitForUrl(subCategory, "/category_products/" + id);
        return awaitNewPage(old);
    }

    public CatalogPage clickBreadcrumbProducts() {
        WebElement old = driver.findElement(CARD_LINKS);
        clickAndWaitForUrl(BREADCRUMB_LINKS, "/products");
        return awaitNewPage(old);
    }

    public String breadcrumbActive() {
        return driver.findElement(BREADCRUMB_ACTIVE).getText().replaceAll("\\s+", " ").trim();
    }

    public int breadcrumbLinkCount() {
        return driver.findElements(BREADCRUMB_LINKS).size();
    }

    public boolean hasLoadMoreButton() {
        return !driver.findElements(LOAD_MORE).isEmpty();
    }

    public boolean hasPageNumbers() {
        return !driver.findElements(PAGE_NUMBERS).isEmpty();
    }

    public String cardName(int id) {
        return card(id).findElement(By.cssSelector(".productinfo p")).getText().trim();
    }

    public String cardPrice(int id) {
        return card(id).findElement(By.cssSelector(".productinfo h2")).getText().trim();
    }

    public ProductDetailsPage viewProduct(int id) {
        clickAndWaitForUrl(By.cssSelector(".choose a[href='/product_details/" + id + "']"),
                "/product_details/" + id);
        return new ProductDetailsPage(driver).waitUntilOpen();
    }

    public CatalogPage addToCartFromCard(int id) {
        By popupTitle = By.cssSelector("#cartModal .modal-title");
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (attempt > 1 && !driver.findElements(popupTitle).isEmpty()
                    && driver.findElement(popupTitle).isDisplayed()) {
                return this;
            }
            WebElement card = card(id);
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", card);
            new org.openqa.selenium.interactions.Actions(driver).moveToElement(card).perform();
            try {
                clickCentered(() -> card(id).findElement(By.cssSelector(".overlay-content a.add-to-cart")),
                        "add-to-cart of product " + id);
            } catch (org.openqa.selenium.ElementNotInteractableException e) {
                System.out.println("RECLICK add-to-cart of product " + id
                        + ": overlay not interactable, attempt " + attempt);
                continue;
            }
            AdPopup.dismissIfPresent(driver);
            try {
                new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(5))
                        .until(ExpectedConditions.visibilityOfElementLocated(popupTitle));
                return this;
            } catch (TimeoutException e) {
                System.out.println("RECLICK add-to-cart of product " + id
                        + ": popup did not appear, attempt " + attempt);
            }
        }
        return this;
    }


    public CatalogPage search(String keyword) {
        WebElement field = awaitVisible(SEARCH_FIELD);
        field.clear();
        field.sendKeys(keyword);
        WebElement oldTitle = driver.findElement(SECTION_TITLE);
        clickCentered(SEARCH_BUTTON);
        wait.until(ExpectedConditions.stalenessOf(oldTitle));
        AdPopup.dismissIfPresent(driver);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(SECTION_TITLE));
        } catch (TimeoutException e) {
            throw new IllegalStateException("Search results page did not appear. " + pageState(), e);
        }
        return this;
    }

    public String sectionTitle() {
        return awaitVisible(SECTION_TITLE).getText().trim();
    }

    public String searchFieldValue() {
        return driver.findElement(SEARCH_FIELD).getDomProperty("value");
    }

    public java.util.List<String> productNames() {
        return driver.findElements(PRODUCT_NAMES).stream()
                .map(e -> e.getText().replaceAll("\\s+", " ").trim())
                .collect(java.util.stream.Collectors.toList());
    }

    public int firstCardId() {
        return number(driver.findElement(CARD_LINKS).getDomAttribute("href"));
    }


    public java.util.List<Integer> productIds() {
        return driver.findElements(CARD_LINKS).stream()
                .map(e -> number(e.getDomAttribute("href")))
                .collect(java.util.stream.Collectors.toList());
    }

    private CatalogPage awaitNewPage(WebElement oldElement) {
        wait.until(ExpectedConditions.stalenessOf(oldElement));
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(CARD_LINKS));
        } catch (TimeoutException e) {
            throw new IllegalStateException("Product list did not appear after navigation. " + pageState(), e);
        }
        return this;
    }

    private WebElement card(int id) {
        return driver.findElement(By.xpath("//a[@href='/product_details/" + id
                + "']/ancestor::div[contains(@class,'product-image-wrapper')]"));
    }

    private static By brandLink(String brand) {
        return By.cssSelector(".brands-name a[href='/brand_products/" + brand + "']");
    }

    private static int number(String text) {
        return Integer.parseInt(text.replaceAll("\\D", ""));
    }
}