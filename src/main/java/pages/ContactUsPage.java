package pages;

import java.nio.file.Path;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import core.AdPopup;
import core.Config;

public class ContactUsPage extends BasePage {

    private static final By FORM = By.id("contact-us-form");
    private static final By NAME = qa("name");
    private static final By EMAIL = qa("email");
    private static final By SUBJECT = qa("subject");
    private static final By MESSAGE = qa("message");
    private static final By SUBMIT = qa("submit-button");
    private static final By FILE = By.name("upload_file");
    private static final By SUCCESS = By.cssSelector(".contact-form .status.alert-success");
    private static final By HOME = By.cssSelector("#form-section a.btn-success");

    public ContactUsPage(WebDriver driver) {
        super(driver);
    }

    public ContactUsPage open() {
        String url = Config.baseUrl() + "contact_us";
        for (int attempt = 1; ; attempt++) {
            driver.get(url);
            AdPopup.dismissIfPresent(driver);
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT));
                return this;
            } catch (TimeoutException e) {
                if (!siteBusy() || attempt == 3) {
                    throw new IllegalStateException("Contact us page did not load. URL=" + driver.getCurrentUrl()
                            + ", title=" + driver.getTitle() + ", attempt=" + attempt
                            + ", siteBusy=" + siteBusy(), e);
                }
            }
        }
    }

    public ContactUsPage enterName(String name) {
        type(NAME, name);
        return this;
    }

    public ContactUsPage enterEmail(String email) {
        type(EMAIL, email);
        return this;
    }

    public ContactUsPage enterSubject(String subject) {
        type(SUBJECT, subject);
        return this;
    }

    public ContactUsPage enterMessage(String message) {
        type(MESSAGE, message);
        return this;
    }

    public ContactUsPage fillAll(String name, String email, String subject, String message) {
        return enterName(name).enterEmail(email).enterSubject(subject).enterMessage(message);
    }

    public ContactUsPage attachFile(Path file) {
        driver.findElement(FILE).sendKeys(file.toString());
        return this;
    }

    public String fileValue() {
        return driver.findElement(FILE).getDomProperty("value");
    }

    public void clickSubmit() {
        clickCentered(SUBMIT);
    }

    public String awaitDialogText() {
        try {
            return wait.until(ExpectedConditions.alertIsPresent()).getText();
        } catch (TimeoutException e) {
            throw new IllegalStateException("Confirmation dialog did not appear. " + pageState(), e);
        }
    }

    public void acceptDialog() {
        driver.switchTo().alert().accept();
    }

    public void dismissDialog() {
        driver.switchTo().alert().dismiss();
    }

    public String awaitSuccessMessage() {
        return awaitVisible(SUCCESS).getText().trim();
    }

    public boolean hasSuccessMessage() {
        List<WebElement> found = driver.findElements(SUCCESS);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }

    public boolean isFormShown() {
        List<WebElement> found = driver.findElements(FORM);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }

    public String emailValidationMessage() {
        return validationMessage("email");
    }

    public void goHome() {
        clickAndWaitForHome(HOME);
    }
}