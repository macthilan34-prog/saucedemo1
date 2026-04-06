package com.saucedemo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class DebugRefresh {
    public static void main(String[] args) throws Exception {
        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        WebDriver driver = new ChromeDriver(opts);

        // Login
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.getCurrentUrl().contains("/inventory.html"));
        System.out.println("After login: " + driver.getCurrentUrl());

        // Refresh with JS
        ((JavascriptExecutor) driver).executeScript("location.reload();");
        Thread.sleep(2000);
        System.out.println("After JS reload: " + driver.getCurrentUrl());

        // Check elements
        try {
            System.out.println("user-name visible: " +
                driver.findElement(By.id("user-name")).isDisplayed());
        } catch (Exception e) {
            System.out.println("user-name NOT FOUND: " + e.getMessage());
        }

        // driver.get(BASE_URL) approach
        driver.get("https://www.saucedemo.com/");
        Thread.sleep(2000);
        System.out.println("After driver.get: " + driver.getCurrentUrl());
        try {
            System.out.println("user-name visible: " +
                driver.findElement(By.id("user-name")).isDisplayed());
        } catch (Exception e) {
            System.out.println("user-name NOT FOUND: " + e.getMessage());
        }

        driver.quit();
    }
}
