package com.saucedemo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class DebugLogout {
    public static void main(String[] args) throws Exception {
        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        WebDriver driver = new ChromeDriver(opts);
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.getCurrentUrl().contains("/inventory.html"));

        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Click burger
        WebElement burger = driver.findElement(By.id("react-burger-menu-btn"));
        System.out.println("Burger button found: " + burger.getText());
        burger.click();
        Thread.sleep(2000);

        // List all sidebar elements
        System.out.println("=== Sidebar elements ===");
        for (WebElement e : driver.findElements(By.cssSelector("#menu_button_container *"))) {
            System.out.println("  <" + e.getTagName() + "> id=" + e.getDomAttribute("id")
                + " class=" + e.getDomAttribute("class") + " text=" + e.getText());
        }

        // Try all possible logout selectors
        By[] selectors = {
            By.id("logout_sidebar_link"),
            By.cssSelector("a[id='logout_sidebar_link']"),
            By.linkText("Logout"),
            By.partialLinkText("Logout"),
            By.cssSelector(".bm-item"),
            By.cssSelector("#menu_button_container a")
        };
        for (By sel : selectors) {
            try {
                WebElement el = driver.findElement(sel);
                System.out.println("FOUND (" + sel + "): " + el.getText());
            } catch (Exception e) {
                System.out.println("NOT FOUND: " + sel);
            }
        }

        driver.quit();
    }
}
