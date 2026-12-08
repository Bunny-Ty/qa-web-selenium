package tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import pages.HomePage;
import pages.TestCasesPage;

public class NavigationTest extends BaseTest {

    @DataProvider(name = "headerItems")
    public Object[][] headerItems() {
        return new Object[][] {
                {"/"}, {"/products"}, {"/view_cart"}, {"/login"},
                {"/test_cases"}, {"/api_list"}, {"/contact_us"}
        };
    }

    @Test(dataProvider = "headerItems",
            description = "TC-NAV-001: Each header item opens the right page")
    public void headerItemOpensRightPage(String href) {
        HomePage home = new HomePage(driver).open();
        if (href.equals("/")) {
            home.goToProducts();
        }
        home.clickHeaderItem(href);
        if (href.equals("/")) {
            Assert.assertEquals(home.slideCount(), 3, "Home page slider not shown after clicking Home");
        } else {
            Assert.assertTrue(driver.getCurrentUrl().contains(href),
                    "Expected URL to contain " + href + " but was " + driver.getCurrentUrl());
        }
    }

    @Test(description = "TC-NAV-003: Header is the same on every page and the current item is highlighted")
    public void headerSameOnEveryPage() {
        HomePage home = new HomePage(driver).open();
        List<String> expected = home.headerHrefs();
        Assert.assertFalse(expected.isEmpty(), "No header items found on the home page");

        for (String href : List.of("/products", "/view_cart", "/test_cases", "/contact_us")) {
            home.clickHeaderItem(href);
            Assert.assertEquals(home.headerHrefs(), expected, "Header items differ on " + href);
            Assert.assertNotEquals(home.headerColor(href), home.headerColor("/"),
                    "Current item " + href + " has the same colour as an inactive item");
        }
    }

    @Test(description = "TC-NAV-004: Logo opens the home page")
    public void logoOpensHome() {
        HomePage home = new HomePage(driver).open();
        home.goToProducts();
        home.clickLogo();
        Assert.assertEquals(home.slideCount(), 3, "Home page slider not shown after clicking the logo");
    }

    @Test(description = "TC-NAV-005: Slider arrows and dots change the slide")
    public void sliderArrowsAndDots() {
        HomePage home = new HomePage(driver).open();
        Assert.assertEquals(home.slideCount(), 3, "Unexpected number of slides");
        Assert.assertEquals(home.slideDotCount(), 3, "Unexpected number of slider dots");

        home.clickSlideDot(2);
        home.awaitSlide(2);
        home.clickSlideDot(0);
        home.awaitSlide(0);

        int before = home.activeSlide();
        home.clickNextSlide();
        int afterNext = home.awaitSlideChangeFrom(before);
        Assert.assertEquals(afterNext, (before + 1) % 3, "Next arrow moved to the wrong slide");

        home.clickPreviousSlide();
        int afterPrevious = home.awaitSlideChangeFrom(afterNext);
        Assert.assertEquals(afterPrevious, (afterNext + 2) % 3, "Previous arrow moved to the wrong slide");
    }

    @Test(description = "TC-NAV-007: Slider Test Cases button opens the Test Cases page")
    public void sliderTestCasesButton() {
        HomePage home = new HomePage(driver).open();
        home.clickSliderTestCasesButton();
        Assert.assertTrue(driver.getCurrentUrl().contains("/test_cases"),
                "Expected the Test Cases page but was " + driver.getCurrentUrl());
    }

    @Test(description = "TC-NAV-007: Slider APIs button opens the API list page")
    public void sliderApisButton() {
        HomePage home = new HomePage(driver).open();
        home.clickSliderApisButton();
        Assert.assertTrue(driver.getCurrentUrl().contains("/api_list"),
                "Expected the API list page but was " + driver.getCurrentUrl());
    }

    @Test(description = "TC-NAV-008: Scroll-up arrow brings the page back to the top")
    public void scrollUpArrow() {
        HomePage home = new HomePage(driver).open();
        home.scrollToBottom();
        home.awaitScrollUpShown();
        home.clickScrollUp();
        home.awaitScrolledToTop();
    }

    @Test(description = "TC-NAV-010: Recommended items arrow shows the other 3 items")
    public void recommendedItemsArrow() {
        HomePage home = new HomePage(driver).open();
        Assert.assertEquals(home.recommendedSlideCount(), 2, "Unexpected number of recommended slides");

        List<String> first = home.activeRecommendedIds();
        Assert.assertEquals(first.size(), 3, "Expected 3 recommended items on the first slide: " + first);

        home.clickRecommendedNext();
        List<String> second = home.awaitRecommendedChangeFrom(first);
        Assert.assertEquals(second.size(), 3, "Expected 3 recommended items on the second slide: " + second);
        Assert.assertTrue(second.stream().noneMatch(first::contains),
                "Second slide repeats items of the first: " + first + " / " + second);
    }

    @Test(description = "TC-NAV-012: Test Cases page lists test cases and shows the steps of one")
    public void testCasesPageShowsSteps() {
        TestCasesPage page = TestCasesPage.open(driver);
        Assert.assertTrue(page.caseCount() > 0, "No test cases listed on the Test Cases page");

        page.openFirstCase();
        page.awaitFirstCaseOpen();
        Assert.assertTrue(page.visibleStepCount() > 0, "The first test case shows no steps");
    }


    @Test(description = "TC-NAV-009: Features Items shows all products without pagination or load more")
    public void featuredItemsShowAllProducts() {
        HomePage home = new HomePage(driver).open();
        int featured = home.featuredCardCount();
        Assert.assertTrue(featured > 0, "No products in Features Items");
        Assert.assertFalse(home.hasPagination(), "Features Items has page numbers");
        Assert.assertFalse(home.hasLoadMoreButton(), "Features Items has a load more button");

        int onProductsPage = new pages.CatalogPage(driver).open().cardCount();
        Assert.assertEquals(featured, onProductsPage,
                "Features Items count differs from the Products page count");
    }
}