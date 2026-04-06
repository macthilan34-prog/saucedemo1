package com.saucedemo.cucumber;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

import static com.saucedemo.utils.Config.BASE_URL;

/**
 * Cucumber Hooks — runs before/after each scenario.
 * Manages WebDriver lifecycle and auto-screenshot on failure.
 */
public class Hooks {

    private static WebDriver driver;
    private static final String SCREENSHOTS_DIR = "screenshots";

    @Before
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--disable-gpu",
            "--window-size=1920,1080"
        );

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.get(BASE_URL);
    }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed()) {
            captureScreenshot(scenario.getName());
        }
        if (driver != null) {
            try {
                driver.quit();
            } catch (WebDriverException ignored) {}
        }
    }

    private void captureScreenshot(String scenarioName) {
        if (driver == null) return;
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path dir = Paths.get(SCREENSHOTS_DIR);
            Files.createDirectories(dir);
            String fileName = scenarioName.replaceAll("[^a-zA-Z0-9_-]", "_")
                + "_" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date())
                + ".png";
            Files.write(dir.resolve(fileName), png);
            System.out.println("[SCREENSHOT] Saved: " + dir.resolve(fileName));
        } catch (WebDriverException e) {
            System.err.println("[SCREENSHOT] Skipped — " + e.getClass().getSimpleName());
        } catch (IOException e) {
            System.err.println("[SCREENSHOT] Write failed: " + e.getMessage());
        }
    }

    /** Returns the shared WebDriver instance to step definitions. */
    public static WebDriver getDriver() {
        return driver;
    }
}
