package com.saucedemo.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/**
 * Page Object for the SauceDemo login page.
 * All interaction with the login form goes through this class.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(id = "user-name")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = ".error-message-container")
    private WebElement errorContainer;

    @FindBy(css = ".error-message-container h3")
    private WebElement errorH3;

    @FindBy(css = ".error-button")
    private WebElement errorDismissBtn;

    @FindBy(css = ".login_logo")
    private WebElement loginLogo;

    @FindBy(css = ".login_credentials")
    private WebElement credentialsSection;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(5));
        PageFactory.initElements(driver, this);
    }

    /** Navigate to the login page. */
    public void open() {
        driver.get("https://www.saucedemo.com/");
    }

    /** Fill both fields and submit. */
    public void login(String username, String password) {
        usernameInput.clear();
        usernameInput.sendKeys(username);
        passwordInput.clear();
        passwordInput.sendKeys(password);
        loginButton.click();
    }

    /** Fill username field only. */
    public void enterUsername(String username) {
        usernameInput.clear();
        usernameInput.sendKeys(username);
    }

    /** Fill password field only. */
    public void enterPassword(String password) {
        passwordInput.clear();
        passwordInput.sendKeys(password);
    }

    /** Click the Login button. */
    public void clickLogin() {
        loginButton.click();
    }

    /** Press Enter on the currently focused element. */
    public void pressEnter() {
        usernameInput.sendKeys(Keys.RETURN);
    }

    /** Dismiss the error message by clicking the × button. */
    public void dismissError() {
        try {
            errorDismissBtn.click();
        } catch (Exception ignored) {}
    }

    // ── Getters for assertions ─────────────────────────────────────────────

    /**
     * Returns the error message text from the h3 element inside
     * .error-message-container. Returns empty string if not present.
     */
    public String getErrorMessage() {
        try {
            // Re-query to avoid stale element after page changes
            WebElement h3 = driver.findElement(By.cssSelector(".error-message-container h3"));
            return h3.getText();
        } catch (NoSuchElementException e) {
            return "";
        }
    }

    /** Whether the error container is currently visible on the page. */
    public boolean isErrorDisplayed() {
        try {
            return errorContainer.isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    public boolean isLoginButtonVisible() {
        return loginButton.isDisplayed();
    }

    public boolean isCredentialsSectionVisible() {
        return credentialsSection.isDisplayed();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public boolean isOnLoginPage() {
        return driver.getCurrentUrl().equals("https://www.saucedemo.com/");
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Checks if autocomplete is set to "off" on both fields.
     * SauceDemo does NOT set autocomplete, so this is informational only.
     */
    public boolean hasAutocompleteOff() {
        String u = usernameInput.getDomAttribute("autocomplete");
        String p = passwordInput.getDomAttribute("autocomplete");
        return "off".equalsIgnoreCase(u) && "off".equalsIgnoreCase(p);
    }

    /** Returns the raw autocomplete attribute values for diagnostic purposes. */
    public String getAutocompleteValues() {
        return "username=" + usernameInput.getDomAttribute("autocomplete")
             + ", password=" + passwordInput.getDomAttribute("autocomplete");
    }

    /** Simulate paste into the username field. */
    public void pasteUsername(String text) {
        usernameInput.sendKeys(text);
    }

    /** Simulate paste into the password field. */
    public void pastePassword(String text) {
        passwordInput.sendKeys(text);
    }
}
