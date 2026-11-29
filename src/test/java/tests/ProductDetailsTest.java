package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import core.CatalogData;
import pages.ProductDetailsPage;

public class ProductDetailsTest extends BaseTest {

    @DataProvider(name = "products")
    public Object[][] products() {
        return CatalogData.PRODUCTS;
    }

    @Test(dataProvider = "products",
            description = "TC-PROD-011: The details page shows the product information")
    public void detailsPageShowsProductInformation(int id, String name, String price, String category, String brand) {
        ProductDetailsPage page = new ProductDetailsPage(driver).open(id);
        Assert.assertTrue(page.name().contains(name), "Name: " + page.name());
        Assert.assertEquals(page.price(), price);
        Assert.assertTrue(page.infoLine("Category:").contains("Category: " + category),
                "Category line: " + page.infoLine("Category:"));
        Assert.assertTrue(page.infoLine("Availability:").contains("In Stock"));
        Assert.assertTrue(page.infoLine("Condition:").contains("New"));
        Assert.assertTrue(page.infoLine("Brand:").contains("Brand: " + brand),
                "Brand line: " + page.infoLine("Brand:"));
        Assert.assertTrue(page.hasQuantityField(), "Quantity field should be shown");
        Assert.assertTrue(page.hasAddToCartButton(), "Add to cart button should be shown");
    }

    @DataProvider(name = "incompleteReviews")
    public Object[][] incompleteReviews() {
        return new Object[][] {
                {"", "", "", "name"},
                {CatalogData.REVIEW_NAME, "", "", "email"},
                {CatalogData.REVIEW_NAME, CatalogData.REVIEW_EMAIL, "", "review"}
        };
    }

    @Test(dataProvider = "incompleteReviews",
            description = "TC-PROD-018: Submitting a review with an empty field is blocked")
    public void reviewWithEmptyFieldIsBlocked(String name, String email, String text, String expectedField) {
        ProductDetailsPage page = new ProductDetailsPage(driver).open(CatalogData.BLUE_TOP_ID);
        page.fillReview(name, email, text);
        page.submitReview();
        Assert.assertEquals(page.focusedFieldId(), expectedField, "Field that should show the bubble");
        Assert.assertFalse(page.fieldMessage(expectedField).isEmpty(), "Validation bubble text");
        Assert.assertFalse(page.thanksShown(), "The form should not be submitted");
    }

    @Test(description = "TC-PROD-019: Submitting a review with an invalid email is blocked")
    public void reviewWithInvalidEmailIsBlocked() {
        ProductDetailsPage page = new ProductDetailsPage(driver).open(CatalogData.BLUE_TOP_ID);
        page.fillReview(CatalogData.REVIEW_NAME, CatalogData.INVALID_EMAIL, CatalogData.REVIEW_TEXT);
        page.submitReview();
        Assert.assertEquals(page.focusedFieldId(), "email");
        Assert.assertFalse(page.fieldMessage("email").isEmpty(), "Validation bubble text");
        Assert.assertFalse(page.thanksShown(), "The form should not be submitted");
    }

    @Test(description = "TC-PROD-020: Submit a valid review")
    public void validReviewShowsThanksAndClearsForm() {
        ProductDetailsPage page = new ProductDetailsPage(driver).open(CatalogData.BLUE_TOP_ID);
        page.fillReview(CatalogData.REVIEW_NAME, CatalogData.REVIEW_EMAIL, CatalogData.REVIEW_TEXT);
        page.submitReview();
        Assert.assertTrue(page.awaitThanks().contains("Thank you for your review."));
        page.awaitThanksGone();
        Assert.assertEquals(page.fieldValue("name"), "");
        Assert.assertEquals(page.fieldValue("email"), "");
        Assert.assertEquals(page.fieldValue("review"), "");
    }
}