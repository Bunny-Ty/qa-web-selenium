package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import pages.SubscriptionFooter;

public class SubscriptionTest extends BaseTest {

    private static final String VALID_EMAIL = "test@example.com";

    @Test(description = "TC-SUB-001: Subscribe is blocked when the email is empty")
    public void subscribeIsBlockedWhenEmailIsEmpty() {
        SubscriptionFooter footer = SubscriptionFooter.open(driver, "");
        String before = footer.cleanUrl();
        footer.clickSubscribe();
        Assert.assertFalse(footer.emailValidationMessage().isEmpty(),
                "A validation bubble should appear on the email field");
        Assert.assertEquals(footer.cleanUrl(), before, "The form should not be submitted");
    }

    @DataProvider(name = "invalidEmails")
    public Object[][] invalidEmails() {
        return new Object[][] {{"test"}, {"test@"}};
    }

    @Test(dataProvider = "invalidEmails",
            description = "TC-SUB-002: Subscribe is blocked for an email in an invalid format")
    public void subscribeIsBlockedForInvalidEmail(String email) {
        SubscriptionFooter footer = SubscriptionFooter.open(driver, "");
        String before = footer.cleanUrl();
        footer.enterEmail(email);
        footer.clickSubscribe();
        Assert.assertFalse(footer.emailValidationMessage().isEmpty(),
                "A validation bubble should appear on the email field for '" + email + "'");
        Assert.assertEquals(footer.cleanUrl(), before, "The form should not be submitted");
    }

    @Test(description = "TC-SUB-003: Subscribe with a valid email shows a success message")
    public void subscribeWithValidEmailShowsSuccessMessage() {
        SubscriptionFooter footer = SubscriptionFooter.open(driver, "");
        footer.enterEmail(VALID_EMAIL);
        footer.clickSubscribe();
        String message = footer.awaitSuccessMessage();
        Assert.assertTrue(message.contains("You have been successfully subscribed!"),
                "Unexpected message: " + message);
        Assert.assertEquals(footer.emailValue(), VALID_EMAIL,
                "The email field should still show the email while the message is displayed");
        footer.awaitSuccessMessageGone();
        Assert.assertEquals(footer.emailValue(), "",
                "The email field should be empty after the message disappears");
    }

    @DataProvider(name = "pagesWithSubscription")
    public Object[][] pagesWithSubscription() {
        return new Object[][] {{""}, {"products"}, {"view_cart"}, {"login"}, {"contact_us"},
                {"product_details/1"}, {"test_cases"}, {"api_list"}};
    }

    @Test(dataProvider = "pagesWithSubscription",
            description = "TC-SUB-005: The subscription area is on every page of the site")
    public void subscriptionAreaIsOnEveryPage(String path) {
        SubscriptionFooter footer = SubscriptionFooter.open(driver, path);
        if (!footer.isShown()) {
            Assert.fail("The subscription area should be shown on /" + path + ". " + footer.diagnostics());
        }
        Assert.assertTrue(footer.title().equalsIgnoreCase("Subscription"),
                "Unexpected title on /" + path + ": " + footer.title());
    }
}