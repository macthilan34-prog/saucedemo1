package com.saucedemo.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

import static com.saucedemo.utils.Config.BASE_URL;

/**
 * Base test class — sets up WebDriver per test method,
 * handles screenshot-on-failure, and provides helper methods.
 */
public abstract class BaseTest {

    /** One driver per test method — avoids stale-session issues. */
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    protected WebDriver getDriver() {
        return driver.get();
    }

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();

        // Headless mode: -Dheadless=false to show real Chrome window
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

        driver.set(new ChromeDriver(options));
        getDriver().manage().window().maximize();
        getDriver().get(BASE_URL);
    }

    /** Quit driver after each test — keeps sessions fresh. */
    @AfterMethod
    public void tearDown() {
        WebDriver d = driver.get();
        if (d != null) {
            try {
                d.quit();
            } catch (WebDriverException ignored) {}
            driver.remove();
        }
    }

    /**
     * Captures a screenshot and saves to screenshots/<testName>_<timestamp>.png.
     * Safe to call even when the driver session is dead.
     *
     * @param testName prefix for the saved file
     */
    public void captureScreenshot(String testName) {
        WebDriver d = driver.get();
        if (d == null) return;

        try {
            byte[] png = ((TakesScreenshot) d).getScreenshotAs(OutputType.BYTES);
            Path dir = Paths.get("screenshots");
            Files.createDirectories(dir);
            String fileName = testName + "_" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date()) + ".png";
            Files.write(dir.resolve(fileName), png);
            System.out.println("[SCREENSHOT] Saved: " + dir.resolve(fileName));
        } catch (WebDriverException e) {
            System.err.println("[SCREENSHOT] Skipped — " + e.getClass().getSimpleName() + ": " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[SCREENSHOT] Write failed: " + e.getMessage());
        }
    }

    /** Navigate back to login and clear all cookies. */
    protected void resetToLoginPage() {
        getDriver().get(BASE_URL);
        getDriver().manage().deleteAllCookies();
    }
}
