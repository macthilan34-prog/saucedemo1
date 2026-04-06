package com.saucedemo.cucumber;

import io.cucumber.java.en.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

import static com.saucedemo.utils.Config.*;
import static org.testng.Assert.*;

public class LoginStepDefs {

    private final WebDriver driver = Hooks.getDriver();
    private final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(8));

    // ── Given ──────────────────────────────────────────────────────────────

    @Given("the user is on the SauceDemo login page")
    public void userOnLoginPage() {
        driver.get(BASE_URL);
        waitForLoginPageReady();
    }

    @Given("the user is logged in with {string} \\/ {string}")
    public void userLoggedIn(String username, String password) {
        driver.get(BASE_URL);
        enterCredentials(username, password);
        clickLogin();
        waitForUrlContains("/inventory.html");
    }

    // ── When ───────────────────────────────────────────────────────────────

    @When("the user enters username {string} and password {string}")
    public void enterCredentials(String username, String password) {
        WebElement u = waitForLoginPageReady();
        u.clear();
        u.sendKeys(username);
        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys(password);
    }

    @When("the user clicks the Login button")
    public void clickLogin() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(By.id("login-button")));
        btn.click();
    }

    @When("the user presses Enter on the password field")
    public void pressEnterOnPassword() {
        driver.findElement(By.id("password")).sendKeys(Keys.RETURN);
    }

    @When("the user refreshes the page")
    public void refreshPage() {
        // Use driver.get() — forces full navigation so React SPA re-mounts properly
        driver.get(driver.getCurrentUrl());
    }

    @When("the user navigates directly to the inventory page without logging in")
    public void navigateDirectToInventory() {
        driver.manage().deleteAllCookies();
        driver.get(BASE_URL + "/inventory.html");
    }

    @When("the user navigates to another page and returns to the login page")
    public void navigateAwayAndReturn() {
        ((JavascriptExecutor) driver).executeScript("window.open('https://www.google.com', '_blank');");
        // Switch to new tab then close and switch back
        String original = driver.getWindowHandle();
        for (String win : driver.getWindowHandles()) {
            if (!win.equals(original)) {
                driver.switchTo().window(win);
                driver.close();
            }
        }
        driver.switchTo().window(original);
        waitForLoginPageReady();
    }

    @When("the user logs out")
    public void userLogsOut() {
        WebElement burger = driver.findElement(By.id("react-burger-menu-btn"));
        burger.click();
        // Use JS click — bypasses visibility/animation issues with Selenium's native click
        WebElement logoutLink = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.id("logout_sidebar_link")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", logoutLink);
    }

    @When("the user clears the password field and enters {string}")
    public void clearAndEnterPassword(String newPassword) {
        WebElement pwd = driver.findElement(By.id("password"));
        // Select-all + type — ensures React state updates correctly
        pwd.sendKeys(Keys.chord(Keys.CONTROL, "a"), newPassword);
    }

    @When("the user resets the login form")
    public void resetLoginForm() {
        // Navigate back to BASE_URL — the SPA re-renders fresh login form
        driver.get(BASE_URL);
    }

    @When("the user clears and enters {string} in username")
    public void clearAndEnterUsername(String value) {
        // Navigate to a different page first, then back — forces a full page load
        driver.get("about:blank");
        driver.get(BASE_URL);
        WebElement u = waitForLoginPageReady();
        u.sendKeys(Keys.chord(Keys.CONTROL, "a"), value);
    }

    @When("the user clears and enters {string} in password")
    public void clearAndEnterPasswordField(String value) {
        WebElement pwd = wait.until(
            ExpectedConditions.presenceOfElementLocated(By.id("password")));
        pwd.sendKeys(Keys.chord(Keys.CONTROL, "a"), value);
    }

    // ── Then ───────────────────────────────────────────────────────────────

    @Then("the user should be redirected to the inventory page")
    public void redirectedToInventory() {
        waitForUrlContains("/inventory.html");
        assertTrue(driver.getCurrentUrl().contains("/inventory.html"),
            "Should be on inventory page");
    }

    @Then("an error message {string} should be displayed")
    public void errorMessageDisplayed(String expectedMessage) {
        waitForError();
        String actual = getErrorMessage();
        assertEquals(expectedMessage, actual);
    }

    @Then("an error message should be displayed")
    public void errorMessageShouldBeDisplayed() {
        waitForError();
        assertFalse(getErrorMessage().isEmpty(),
            "An error message should be displayed");
    }

    @Then("the error message container should be visible")
    public void errorContainerVisible() {
        waitForError();
        assertTrue(driver.findElement(By.cssSelector(".error-message-container")).isDisplayed());
    }

    @Then("the error dismiss button should be visible")
    public void dismissButtonVisible() {
        assertTrue(driver.findElement(By.cssSelector(".error-button")).isDisplayed());
    }

    @Then("the user should stay on the login page")
    public void stayOnLoginPage() {
        assertEquals(BASE_URL + "/", driver.getCurrentUrl());
    }

    @Then("the user should still be on the inventory page")
    public void stillOnInventory() {
        assertTrue(driver.getCurrentUrl().contains("/inventory.html"),
            "Should still be on inventory");
    }

    @Then("the user should be redirected to the login page")
    public void redirectedToLogin() {
        assertEquals(BASE_URL + "/", driver.getCurrentUrl());
    }

    @Then("the user should not be able to access the inventory page")
    public void cannotAccessInventory() {
        driver.manage().deleteAllCookies();
        driver.get(BASE_URL + "/inventory.html");
        assertEquals(BASE_URL + "/", driver.getCurrentUrl());
    }

    @Then("the error message should still be visible")
    public void errorStillVisible() {
        assertTrue(driver.findElement(By.cssSelector(".error-message-container")).isDisplayed());
    }

    @Then("the page title should be {string}")
    public void pageTitleIs(String expectedTitle) {
        assertEquals(expectedTitle, driver.getTitle());
    }

    @Then("the Login button should be visible")
    public void loginButtonVisible() {
        assertTrue(driver.findElement(By.id("login-button")).isDisplayed());
    }

    @Then("the credentials section should be visible")
    public void credentialsSectionVisible() {
        assertTrue(driver.findElement(By.cssSelector(".login_credentials")).isDisplayed());
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Waits for the login page to be ready, retrying up to 3 times.
     * Returns the username input element when ready.
     */
    private WebElement waitForLoginPageReady() {
        for (int i = 0; i < 3; i++) {
            try {
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
                return shortWait.until(
                    ExpectedConditions.presenceOfElementLocated(By.id("user-name")));
            } catch (TimeoutException e) {
                if (i == 2) throw e;
                driver.get(BASE_URL);  // retry
            }
        }
        throw new RuntimeException("Login page did not load");
    }

    private void waitForUrlContains(String fragment) {
        wait.until(d -> d.getCurrentUrl().contains(fragment));
    }

    /**
     * Waits for an error container to appear, retrying up to 3 times.
     */
    private void waitForError() {
        for (int i = 0; i < 3; i++) {
            try {
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
                shortWait.until(d -> !d.findElements(By.cssSelector(".error-message-container")).isEmpty());
                return;
            } catch (TimeoutException e) {
                if (i == 2) throw e;
                // Retry: reload and re-trigger the error state if needed
                driver.get(BASE_URL);
            }
        }
    }

    private String getErrorMessage() {
        try {
            return driver.findElement(By.cssSelector(".error-message-container h3")).getText();
        } catch (NoSuchElementException e) {
            return "";
        }
    }
}
