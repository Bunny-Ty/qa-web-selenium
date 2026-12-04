package tests;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import pages.CatalogPage;

public class SearchTest extends BaseTest {

    private static void assertTitle(CatalogPage page, String expected) {
        Assert.assertTrue(page.sectionTitle().equalsIgnoreCase(expected),
                "Unexpected section title: " + page.sectionTitle());
    }

    private static void assertEveryNameContains(List<String> names, String phrase) {
        Assert.assertFalse(names.isEmpty(), "Search for '" + phrase + "' should show products");
        for (String name : names) {
            Assert.assertTrue(name.toLowerCase().contains(phrase.toLowerCase()),
                    "Product without '" + phrase + "' in its name: " + name);
        }
    }

    @Test(description = "TC-SEARCH-001: Search shows the products that match the keyword and hides the others")
    public void searchShowsMatchingProducts() {
        CatalogPage page = new CatalogPage(driver).open().search("top");
        assertTitle(page, "Searched Products");
        Assert.assertTrue(driver.getCurrentUrl().contains("/products?search=top"),
                "Unexpected URL: " + driver.getCurrentUrl());
        Assert.assertEquals(page.searchFieldValue(), "top", "The search field should keep the keyword");
        List<String> names = page.productNames();
        Assert.assertTrue(names.stream().anyMatch(n -> n.toLowerCase().contains("top")),
                "At least one product should have 'top' in its name: " + names);
        Assert.assertTrue(names.stream().anyMatch(n -> n.contains("Blue Top")),
                "Blue Top should be in the results: " + names);
        Assert.assertTrue(names.stream().noneMatch(n -> n.contains("Men Tshirt")),
                "Men Tshirt should not be in the results: " + names);
    }

    @Test(description = "TC-SEARCH-002: Search does not depend on capital letters")
    public void searchIgnoresCapitalLetters() {
        CatalogPage page = new CatalogPage(driver).open().search("top");
        List<Integer> lower = new ArrayList<>(page.productIds());
        List<Integer> upper = new ArrayList<>(page.search("TOP").productIds());
        Collections.sort(lower);
        Collections.sort(upper);
        Assert.assertFalse(lower.isEmpty(), "Search for 'top' should show products");
        Assert.assertEquals(upper, lower, "'TOP' should show the same products as 'top'");
    }

    @Test(description = "TC-SEARCH-003: Search for a word that no product has shows no products")
    public void searchWithNoMatchShowsNoProducts() {
        CatalogPage page = new CatalogPage(driver).open().search("zzzz");
        assertTitle(page, "Searched Products");
        Assert.assertEquals(page.cardCount(), 0, "No product should be shown for 'zzzz'");
    }

    @Test(description = "TC-SEARCH-004: Search with an empty field shows all products")
    public void searchWithEmptyFieldShowsAllProducts() {
        CatalogPage page = new CatalogPage(driver).open();
        int all = page.cardCount();
        page.search("");
        assertTitle(page, "All Products");
        Assert.assertEquals(page.cardCount(), all, "An empty search should show all products");
    }

    @DataProvider(name = "twoWords")
    public Object[][] twoWords() {
        return new Object[][] {{"blue top"}, {"sleeveless dress"}};
    }

    @Test(dataProvider = "twoWords",
            description = "TC-SEARCH-005: Search with two words shows products with the whole phrase")
    public void searchWithTwoWordsShowsProductsWithWholePhrase(String phrase) {
        CatalogPage page = new CatalogPage(driver).open().search(phrase);
        assertEveryNameContains(page.productNames(), phrase);
    }

    @Test(description = "TC-SEARCH-008: Add to cart and View Product work on the search results")
    public void addToCartAndViewProductWorkOnSearchResults() {
        CatalogPage page = new CatalogPage(driver).open().search("top");
        int id = page.firstCardId();
        page.addToCartFromCard(id);
        String popup = page.awaitAddedPopup();
        Assert.assertTrue(popup.contains("Added!") && popup.contains("Your product has been added to cart."),
                "Popup: " + popup);
        page.continueShopping();
        pages.ProductDetailsPage details = page.viewProduct(id);
        Assert.assertTrue(details.cleanUrl().contains("/product_details/" + id),
                "Unexpected URL: " + details.cleanUrl());
    }

    @Test(description = "TC-SEARCH-011: Search with a very long text does not break the page")
    public void searchWithVeryLongTextDoesNotBreakPage() {
        String longText = "a".repeat(100);
        CatalogPage page = new CatalogPage(driver).open().search(longText);
        assertTitle(page, "Searched Products");
        Assert.assertEquals(page.cardCount(), 0, "No product should be shown for the long text");
        Assert.assertEquals(page.searchFieldValue(), longText, "The search field should keep the whole text");
    }
}