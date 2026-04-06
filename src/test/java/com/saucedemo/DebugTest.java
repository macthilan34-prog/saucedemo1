package com.saucedemo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.List;

/** Debug: test error-dismiss and navigation behavior. */
public class DebugTest {
    public static void main(String[] args) throws Exception {
        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        WebDriver driver = new ChromeDriver(opts);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get("https://www.saucedemo.com/");

        // Trigger error
        driver.findElement(By.id("user-name")).sendKeys("wrong");
        driver.findElement(By.id("password")).sendKeys("wrong");
        driver.findElement(By.id("login-button")).click();
        wait.withTimeout(Duration.ofSeconds(3)).until(d -> d.findElements(By.cssSelector(".error-message-container")).size() > 0);
        System.out.println("Error visible: " + driver.findElement(By.cssSelector(".error-message-container")).isDisplayed());

        // Try clicking dismiss
        WebElement dismissBtn = driver.findElement(By.cssSelector(".error-button"));
        System.out.println("Dismiss button tag: " + dismissBtn.getTagName());
        System.out.println("Dismiss button displayed: " + dismissBtn.isDisplayed());
        dismissBtn.click();
        Thread.sleep(500);

        List<WebElement> errors = driver.findElements(By.cssSelector(".error-message-container"));
        System.out.println("Error container count after dismiss: " + errors.size());
        if (!errors.isEmpty()) {
            System.out.println("Error still displayed: " + errors.get(0).isDisplayed());
        }

        // Test: navigate away then back
        driver.navigate().to("https://www.google.com");
        driver.navigate().back();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-name")));
        errors = driver.findElements(By.cssSelector(".error-message-container"));
        System.out.println("Error count after back: " + errors.size());
        if (!errors.isEmpty()) {
            System.out.println("Error displayed after back: " + errors.get(0).isDisplayed());
        }

        // Test: reload
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("locked");
        driver.findElement(By.id("password")).sendKeys("sauce");
        driver.findElement(By.id("login-button")).click();
        wait.withTimeout(Duration.ofSeconds(3)).until(d -> d.findElements(By.cssSelector(".error-message-container")).size() > 0);
        driver.navigate().refresh();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-name")));
        errors = driver.findElements(By.cssSelector(".error-message-container"));
        System.out.println("Error count after refresh: " + errors.size());
        if (!errors.isEmpty()) {
            System.out.println("Error displayed after refresh: " + errors.get(0).isDisplayed());
        }

        driver.quit();
    }
}
