package core;

import java.nio.file.Path;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create() {
        return create(null);
    }

    public static WebDriver create(Path downloadDir) {
        boolean headless = Boolean.getBoolean("headless");
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        if (downloadDir != null) {
            options.setExperimentalOption("prefs", Map.of(
                    "download.default_directory", downloadDir.toString(),
                    "download.prompt_for_download", false));
        }
        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(java.time.Duration.ofSeconds(60));
        if (!headless) {
            driver.manage().window().maximize();
        }
        return driver;
    }
}