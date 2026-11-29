package tests;

import java.util.Arrays;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import core.CatalogData;
import core.Config;
import pages.CatalogPage;
import pages.ProductDetailsPage;

public class CatalogTest extends BaseTest {

    @Test(description = "TC-PROD-001: The number of products on All Products equals the sum of the brand counts")
    public void productCountEqualsSumOfBrandCounts() {
        CatalogPage page = new CatalogPage(driver).open();
        Assert.assertEquals(page.cardCount(), page.sumOfBrandNumbers(),
                "Product cards should equal the sum of the brand numbers");
        Assert.assertFalse(page.hasLoadMoreButton(), "There should be no load more button");
        Assert.assertFalse(page.hasPageNumbers(), "There should be no page numbers");
    }

    @DataProvider(name = "categories")
    public Object[][] categories() {
        return CatalogData.CATEGORIES;
    }

    @Test(dataProvider = "categories",
            description = "TC-PROD-002: A category page shows the products of the chosen sub-category")
    public void categoryPageShowsProductsOfSubCategory(String group, String name, int id, int expectedCount) {
        CatalogPage page = new CatalogPage(driver).open().openCategory(group, id);
        Assert.assertTrue(page.cleanUrl().endsWith("/category_products/" + id),
                "Unexpected URL: " + page.cleanUrl());
        Assert.assertEquals(page.breadcrumbActive(), group + " > " + name);
        Assert.assertEquals(page.cardCount(), expectedCount, "Number of products on " + group + " > " + name);
    }

    @DataProvider(name = "brands")
    public Object[][] brands() {
        return Arrays.stream(CatalogData.BRANDS).map(b -> new Object[] {b}).toArray(Object[][]::new);
    }

    @Test(dataProvider = "brands",
            description = "TC-PROD-003: A brand page shows the products of the chosen brand")
    public void brandPageShowsProductsOfBrand(String brand) {
        CatalogPage page = new CatalogPage(driver).open();
        int expected = page.brandNumber(brand);
        page.openBrand(brand);
        Assert.assertTrue(page.cleanUrl().endsWith("/brand_products/" + brand),
                "Unexpected URL: " + page.cleanUrl());
        Assert.assertEquals(page.cardCount(), expected, "Number of products of " + brand);
    }

    @DataProvider(name = "breadcrumbPages")
    public Object[][] breadcrumbPages() {
        return new Object[][] {
                {"category_products/1", "Women > Dress"},
                {"brand_products/Biba", "Biba"}
        };
    }

    @Test(dataProvider = "breadcrumbPages",
            description = "TC-PROD-004: The breadcrumb shows the path and only Products can be clicked")
    public void breadcrumbShowsPathAndOnlyProductsIsClickable(String path, String expectedActive) {
        CatalogPage page = new CatalogPage(driver).openPath(path);
        Assert.assertEquals(page.breadcrumbActive(), expectedActive);
        Assert.assertEquals(page.breadcrumbLinkCount(), 1, "Only Products should be a link");
        page.clickBreadcrumbProducts();
        Assert.assertEquals(page.cleanUrl(), Config.baseUrl() + "products");
    }

    @Test(description = "TC-PROD-005: Changing from a brand page to a category page does not keep the old filter")
    public void categoryPageDoesNotKeepBrandFilter() {
        CatalogPage page = new CatalogPage(driver).openPath("brand_products/Biba").openCategory("Women", 1);
        Assert.assertEquals(page.breadcrumbActive(), "Women > Dress");
        Assert.assertEquals(page.cardCount(), (int) CatalogData.CATEGORIES[0][3],
                "Only the products of Women > Dress should be shown");
    }

    @Test(description = "TC-PROD-010: View Product opens the details page of the chosen product")
    public void viewProductOpensDetailsOfChosenProduct() {
        int id = CatalogData.BLUE_TOP_ID;
        CatalogPage page = new CatalogPage(driver).open();
        String name = page.cardName(id);
        String price = page.cardPrice(id);
        ProductDetailsPage details = page.viewProduct(id);
        Assert.assertTrue(details.cleanUrl().contains("/product_details/" + id),
                "Unexpected URL: " + details.cleanUrl());
        Assert.assertEquals(details.name(), name, "Name on the details page");
        Assert.assertEquals(details.price(), price, "Price on the details page");
    }
}