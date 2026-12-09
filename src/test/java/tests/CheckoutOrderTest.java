package tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import core.Config;
import core.DriverFactory;
import core.TestData;
import pages.CartPage;
import pages.CatalogPage;
import pages.CheckoutPage;
import pages.PaymentPage;

public class CheckoutOrderTest extends AccountBaseTest {

    private Path downloadDir;
    private PaymentPage payment;
    private int total;

    @BeforeMethod(dependsOnMethods = {"setUp", "prepareCredentials"})
    public void placeOrder() throws IOException {
        driver.quit();
        downloadDir = Files.createTempDirectory("invoice");
        driver = DriverFactory.create(downloadDir);
        registerNewAccount();
        new CatalogPage(driver).open().addToCartFromCard(1).continueShopping();
        new CartPage(driver).open();
        CheckoutPage checkout = new CheckoutPage(driver).proceedFromCart();
        total = checkout.totalAmount();
        checkout.placeOrder();
        payment = new PaymentPage(driver).waitUntilLoaded()
                .fillCard("Test User", "1111 2222 3333 4444", "311", "03", "2030").pay();
    }

    @AfterMethod(alwaysRun = true)
    public void deleteDownloads() throws IOException {
        if (downloadDir != null && Files.exists(downloadDir)) {
            try (var files = Files.list(downloadDir)) {
                for (Path file : (Iterable<Path>) files::iterator) {
                    Files.deleteIfExists(file);
                }
            }
            Files.deleteIfExists(downloadDir);
        }
        downloadDir = null;
    }

    @Test(description = "TC-CHECKOUT-007")
    public void downloadInvoiceAndContinueWork() throws IOException {
        Path invoice = downloadDir.resolve("invoice.txt");
        payment.downloadInvoice();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> Files.exists(invoice));
        } catch (org.openqa.selenium.TimeoutException e) {
            try (var files = Files.list(downloadDir)) {
                System.out.println("DOWNLOAD timeout, dir has: "
                        + files.map(f -> f.getFileName().toString()).toList() + ", url=" + payment.currentUrl());
            }
            throw e;
        }
        Assert.assertEquals(Files.readString(invoice),
                "Hi " + TestData.NAME + ", Your total purchase amount is " + total + ". Thank you");
        payment.continueToHome();
        Assert.assertEquals(payment.cleanUrl(), Config.baseUrl());
    }

    @Test(description = "TC-CHECKOUT-008")
    public void cartIsEmptyAfterTheOrder() {
        CartPage cart = new CartPage(driver).open();
        Assert.assertEquals(cart.rowCount(), 0);
    }
}