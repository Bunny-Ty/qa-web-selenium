package pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import core.Config;

public class TestCasesPage extends BasePage {

    private static final By CASE_LINKS = By.cssSelector(".panel-title a[href^='#collapse']");
    private static final By FIRST_CASE_LINK = By.cssSelector(".panel-title a[href='#collapse1']");
    private static final By FIRST_CASE_BODY = By.cssSelector("#collapse1.in");
    private static final By FIRST_CASE_STEPS = By.cssSelector("#collapse1 li.list-group-item");

    public TestCasesPage(WebDriver driver) {
        super(driver);
    }

    public static TestCasesPage open(WebDriver driver) {
        TestCasesPage page = new TestCasesPage(driver);
        for (int attempt = 1; attempt <= 3; attempt++) {
            driver.get(Config.baseUrl() + "test_cases");
            if (!page.siteBusy()) {
                break;
            }
        }
        page.wait.until(ExpectedConditions.presenceOfElementLocated(CASE_LINKS));
        return page;
    }

    public int caseCount() {
        return driver.findElements(CASE_LINKS).size();
    }

    public void openFirstCase() {
        clickCentered(FIRST_CASE_LINK);
    }

    public void awaitFirstCaseOpen() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(FIRST_CASE_BODY));
        } catch (TimeoutException e) {
            throw new IllegalStateException("The first test case did not open. " + pageState(), e);
        }
    }

    public int visibleStepCount() {
        List<WebElement> steps = driver.findElements(FIRST_CASE_STEPS);
        return (int) steps.stream().filter(WebElement::isDisplayed).count();
    }
}