package pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import core.AdPopup;

import core.Config;

public class HomePage extends BasePage {

    private static final By PRODUCTS_LINK = By.cssSelector("a[href='/products']");
    private static final By LOGIN_LINK = By.cssSelector("ul.navbar-nav a[href='/login']");
    private static final By LOGOUT_LINK = By.cssSelector("a[href='/logout']");
    private static final By DELETE_ACCOUNT_LINK = By.cssSelector("a[href='/delete_account']");
    private static final By LOGGED_IN_AS = By.xpath(
            "//ul[contains(@class,'navbar-nav')]//li[contains(normalize-space(.),'Logged in as')]");

    private static final String ACTIVE_SLIDE_SCRIPT =
            "var it=document.querySelectorAll('#slider-carousel .item');"
                    + "for(var i=0;i<it.length;i++){if(it[i].classList.contains('active'))return i;}return -1;";
    private static final String RECOMMENDED_IDS_SCRIPT =
            "return Array.from(document.querySelectorAll('#recommended-item-carousel .item.active a.add-to-cart'))"
                    + ".map(function(a){return a.getAttribute('data-product-id');}).join(',');";
    private static final By SLIDES = By.cssSelector("#slider-carousel .item");
    private static final By SLIDE_DOTS = By.cssSelector("#slider-carousel ol.carousel-indicators li");
    private static final By NEXT_SLIDE = By.cssSelector("#slider-carousel a.right.control-carousel");
    private static final By PREVIOUS_SLIDE = By.cssSelector("#slider-carousel a.left.control-carousel");
    private static final By SLIDER_TEST_CASES = By.cssSelector("#slider-carousel .item.active a.test_cases_list");
    private static final By SLIDER_APIS = By.cssSelector("#slider-carousel .item.active a.apis_list");
    private static final By SCROLL_UP = By.id("scrollUp");
    private static final By FEATURED_CARDS = By.cssSelector(".features_items .product-image-wrapper");
    private static final By PAGINATION = By.cssSelector(".pagination");
    private static final By LOAD_MORE = By.xpath(
            "//*[(self::a or self::button) and contains(translate(normalize-space(.),'LOADMORE','loadmore'),'load more')]");
    private static final By RECOMMENDED_ITEMS = By.cssSelector("#recommended-item-carousel .item");
    private static final By RECOMMENDED_NEXT = By.cssSelector(
            "#recommended-item-carousel a.right.recommended-item-control");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(Config.baseUrl());
        return this;
    }

    public ProductsPage goToProducts() {
        clickAndWaitForUrl(PRODUCTS_LINK, "/products");
        return new ProductsPage(driver);
    }

    public boolean isLoggedIn() {
        waitForHeader();
        return !driver.findElements(DELETE_ACCOUNT_LINK).isEmpty();
    }

    public boolean isLogoutShown() {
        waitForHeader();
        return !driver.findElements(LOGOUT_LINK).isEmpty();
    }

    public String loggedInText() {
        return driver.findElement(LOGGED_IN_AS).getText().trim();
    }

    public boolean isLoginLinkShown() {
        waitForHeader();
        return !driver.findElements(LOGIN_LINK).isEmpty();
    }

    public boolean isLoggedInTextShown() {
        waitForHeader();
        return !driver.findElements(LOGGED_IN_AS).isEmpty();
    }

    public AccountPage deleteAccount() {
        clickAndWaitForUrl(DELETE_ACCOUNT_LINK, "/delete_account");
        return new AccountPage(driver);
    }

    public LoginPage logout() {
        clickAndWaitForUrl(LOGOUT_LINK, "/login");
        return new LoginPage(driver).waitUntilLoaded();
    }

    public int addRecommendedToCart() {
        AdPopup.dismissIfPresent(driver);
        By locator = By.cssSelector("#recommended-item-carousel .item.active a.add-to-cart");
        WebElement button = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        int id = Integer.parseInt(button.getDomAttribute("data-product-id"));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", button);
        button.click();
        AdPopup.dismissIfPresent(driver);
        return id;
    }

    private void waitForHeader() {
        wait.until((ExpectedCondition<Boolean>) d ->
                !d.findElements(DELETE_ACCOUNT_LINK).isEmpty() || !d.findElements(LOGIN_LINK).isEmpty());
    }

    public int slideCount() {
        return driver.findElements(SLIDES).size();
    }

    public int slideDotCount() {
        return driver.findElements(SLIDE_DOTS).size();
    }

    public int activeSlide() {
        return ((Number) ((JavascriptExecutor) driver).executeScript(ACTIVE_SLIDE_SCRIPT)).intValue();
    }

    public void clickNextSlide() {
        clickCentered(NEXT_SLIDE);
    }

    public void clickPreviousSlide() {
        clickCentered(PREVIOUS_SLIDE);
    }

    public void clickSlideDot(int index) {
        clickCentered(By.cssSelector("#slider-carousel ol.carousel-indicators li[data-slide-to='" + index + "']"));
    }

    public int awaitSlideChangeFrom(int before) {
        try {
            wait.until(d -> activeSlide() != before);
        } catch (TimeoutException e) {
            throw new IllegalStateException("The slide did not change from " + before + ". " + pageState(), e);
        }
        return activeSlide();
    }

    public void awaitSlide(int index) {
        try {
            wait.until(d -> activeSlide() == index);
        } catch (TimeoutException e) {
            throw new IllegalStateException("The slider did not show slide " + index + ", active="
                    + activeSlide() + ". " + pageState(), e);
        }
    }

    public void clickSliderTestCasesButton() {
        clickAndWaitForUrl(SLIDER_TEST_CASES, "/test_cases");
    }

    public void clickSliderApisButton() {
        clickAndWaitForUrl(SLIDER_APIS, "/api_list");
    }

    public boolean isScrollUpShown() {
        List<WebElement> found = driver.findElements(SCROLL_UP);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }

    public void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public void awaitScrollUpShown() {
        try {
            wait.until(d -> isScrollUpShown());
        } catch (TimeoutException e) {
            throw new IllegalStateException("The scroll-up arrow did not appear. " + pageState(), e);
        }
    }

    public void clickScrollUp() {
        clickCentered(SCROLL_UP);
    }

    public double scrollY() {
        return ((Number) ((JavascriptExecutor) driver).executeScript("return window.scrollY;")).doubleValue();
    }

    public void awaitScrolledToTop() {
        try {
            wait.until(d -> scrollY() <= 0);
        } catch (TimeoutException e) {
            throw new IllegalStateException("The page did not scroll to the top, scrollY=" + scrollY(), e);
        }
    }

    public int featuredCardCount() {
        return driver.findElements(FEATURED_CARDS).size();
    }

    public boolean hasPagination() {
        return !driver.findElements(PAGINATION).isEmpty();
    }

    public boolean hasLoadMoreButton() {
        return !driver.findElements(LOAD_MORE).isEmpty();
    }

    public int recommendedSlideCount() {
        return driver.findElements(RECOMMENDED_ITEMS).size();
    }

    public List<String> activeRecommendedIds() {
        String ids = String.valueOf(((JavascriptExecutor) driver).executeScript(RECOMMENDED_IDS_SCRIPT));
        return List.of(ids.split(",")).stream().filter(s -> !s.isEmpty()).toList();
    }

    public void clickRecommendedNext() {
        clickCentered(RECOMMENDED_NEXT);
    }

    public List<String> awaitRecommendedChangeFrom(List<String> before) {
        try {
            wait.until(d -> !activeRecommendedIds().equals(before));
        } catch (TimeoutException e) {
            throw new IllegalStateException("The recommended items did not change from " + before
                    + ". " + pageState(), e);
        }
        return activeRecommendedIds();
    }
}