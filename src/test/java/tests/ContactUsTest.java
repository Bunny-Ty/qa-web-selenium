package tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import core.Config;
import pages.ContactUsPage;

public class ContactUsTest extends BaseTest {

    private static final String NAME = "Test User";
    private static final String EMAIL = "test@example.com";
    private static final String SUBJECT = "Test subject";
    private static final String MESSAGE = "Test message";
    private static final String DIALOG = "Press OK to proceed!";
    private static final String SUCCESS = "Success! Your details have been submitted successfully.";

    @Test(description = "TC-CONTACT-001: Submit is blocked when all fields are empty")
    public void submitIsBlockedWhenAllFieldsAreEmpty() {
        ContactUsPage page = new ContactUsPage(driver).open();
        page.clickSubmit();
        Assert.assertFalse(page.emailValidationMessage().isEmpty(),
                "A validation bubble should appear on the email field");
        Assert.assertFalse(page.hasSuccessMessage(), "The form should not be submitted");
        Assert.assertTrue(page.isFormShown(), "The form should stay open");
    }

    @DataProvider(name = "invalidEmails")
    public Object[][] invalidEmails() {
        return new Object[][] {{"test"}, {"test@"}};
    }

    @Test(dataProvider = "invalidEmails",
            description = "TC-CONTACT-002: Submit is blocked for an email in an invalid format")
    public void submitIsBlockedForInvalidEmail(String email) {
        ContactUsPage page = new ContactUsPage(driver).open();
        page.fillAll(NAME, email, SUBJECT, MESSAGE).clickSubmit();
        Assert.assertFalse(page.emailValidationMessage().isEmpty(),
                "A validation bubble should appear on the email field for '" + email + "'");
        Assert.assertFalse(page.hasSuccessMessage(), "The form should not be submitted");
        Assert.assertTrue(page.isFormShown(), "The form should stay open");
    }

    @Test(description = "TC-CONTACT-003: A message with all fields filled shows a confirmation dialog and then a success message")
    public void messageShowsDialogAndThenSuccessMessage() {
        ContactUsPage page = new ContactUsPage(driver).open();
        page.fillAll(NAME, EMAIL, SUBJECT, MESSAGE).clickSubmit();
        Assert.assertEquals(page.awaitDialogText(), DIALOG, "Unexpected dialog text");
        page.acceptDialog();
        String message = page.awaitSuccessMessage();
        Assert.assertTrue(message.contains(SUCCESS), "Unexpected message: " + message);
    }

    @Test(description = "TC-CONTACT-004: Cancel in the confirmation dialog keeps the form open")
    public void cancelInDialogKeepsFormOpen() {
        ContactUsPage page = new ContactUsPage(driver).open();
        page.fillAll(NAME, EMAIL, SUBJECT, MESSAGE).clickSubmit();
        Assert.assertEquals(page.awaitDialogText(), DIALOG, "Unexpected dialog text");
        page.dismissDialog();
        Assert.assertTrue(page.isFormShown(), "The form should stay open after Cancel");
        Assert.assertFalse(page.hasSuccessMessage(), "No success message should be displayed after Cancel");
    }

    @Test(description = "TC-CONTACT-005: The Home button after a successful message opens the home page")
    public void homeButtonOpensHomePage() {
        ContactUsPage page = new ContactUsPage(driver).open();
        page.fillAll(NAME, EMAIL, SUBJECT, MESSAGE).clickSubmit();
        page.awaitDialogText();
        page.acceptDialog();
        page.awaitSuccessMessage();
        page.goHome();
        Assert.assertEquals(page.cleanUrl(), Config.baseUrl(), "Unexpected URL: " + page.cleanUrl());
    }

    @Test(description = "TC-CONTACT-006: A message with a small text file attached is sent")
    public void messageWithSmallFileIsSent() throws IOException {
        Path file = Files.createTempFile("contact", ".txt");
        try {
            Files.writeString(file, "Test attachment");
            ContactUsPage page = new ContactUsPage(driver).open();
            page.fillAll(NAME, EMAIL, SUBJECT, MESSAGE).attachFile(file);
            Assert.assertTrue(page.fileValue().endsWith(file.getFileName().toString()),
                    "The file input should show the chosen file, but shows: " + page.fileValue());
            page.clickSubmit();
            Assert.assertEquals(page.awaitDialogText(), DIALOG, "Unexpected dialog text");
            page.acceptDialog();
            String message = page.awaitSuccessMessage();
            Assert.assertTrue(message.contains(SUCCESS), "Unexpected message: " + message);
        } finally {
            Files.deleteIfExists(file);
        }
    }
}