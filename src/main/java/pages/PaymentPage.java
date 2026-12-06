package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class PaymentPage extends BasePage {

    private static final By NAME = qa("name-on-card");
    private static final By NUMBER = qa("card-number");
    private static final By CVC = qa("cvc");
    private static final By MONTH = qa("expiry-month");
    private static final By YEAR = qa("expiry-year");
    private static final By PAY = qa("pay-button");
    private static final By ORDER_PLACED = qa("order-placed");
    private static final By CONTINUE = qa("continue-button");
    private static final By INVOICE = By.cssSelector("a[href*='invoice']");

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    public PaymentPage waitUntilLoaded() {
        awaitVisible(PAY);
        return this;
    }

    public boolean hasAllCardFields() {
        return !driver.findElements(NAME).isEmpty() && !driver.findElements(NUMBER).isEmpty()
                && !driver.findElements(CVC).isEmpty() && !driver.findElements(MONTH).isEmpty()
                && !driver.findElements(YEAR).isEmpty();
    }

    public PaymentPage fillName(String value) {
        type(NAME, value);
        return this;
    }

    public PaymentPage fillNumber(String value) {
        type(NUMBER, value);
        return this;
    }

    public PaymentPage fillCvc(String value) {
        type(CVC, value);
        return this;
    }

    public PaymentPage fillExpiry(String month, String year) {
        type(MONTH, month);
        type(YEAR, year);
        return this;
    }

    public PaymentPage fillCard(String name, String number, String cvc, String month, String year) {
        return fillName(name).fillNumber(number).fillCvc(cvc).fillExpiry(month, year);
    }

    public void clickPay() {
        clickCentered(PAY);
    }

    public void downloadInvoice() {
        clickCentered(INVOICE);
    }

    public PaymentPage pay() {
        clickAndWaitForUrl(PAY, "payment_done");
        awaitVisible(ORDER_PLACED);
        return this;
    }

    public String orderPlacedTitle() {
        return awaitVisible(ORDER_PLACED).getText().trim();
    }

    public String confirmationText() {
        return awaitVisible(By.xpath("//p[contains(text(),'Your order has been confirmed')]"))
                .getText().replaceAll("\\s+", " ").trim();
    }

    public int orderNumberFromUrl() {
        String url = cleanUrl();
        return Integer.parseInt(url.substring(url.indexOf("payment_done/") + "payment_done/".length())
                .replaceAll("\\D.*$", ""));
    }

    public boolean hasInvoiceButton() {
        return !driver.findElements(INVOICE).isEmpty();
    }

    public String activeFieldQa() {
        return activeFieldDataQa();
    }

    public String fieldValidationMessage(String dataQa) {
        return validationMessage(dataQa);
    }

    public void continueToHome() {
        clickAndWaitForHome(CONTINUE);
    }
}