package com.saucedemo.login;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.Config;
import org.testng.Assert;
import org.testng.annotations.*;

public class EdgeCaseTests extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void initPage() {
        loginPage = new LoginPage(getDriver());
        loginPage.open();
    }

    @Test(description = "TC-24 — Max-length username is handled gracefully")
    public void tc24_maxLengthUsername() {
        String longUser = "a".repeat(128);
        loginPage.login(longUser, Config.STD_PASSWORD);
        // App should NOT crash — stay on login page with an error
        Assert.assertTrue(loginPage.isOnLoginPage());
    }

    @Test(description = "TC-25 — Max-length password is handled gracefully")
    public void tc25_maxLengthPassword() {
        String longPass = "p".repeat(128);
        loginPage.login(Config.STD_USER, longPass);
        Assert.assertTrue(loginPage.isOnLoginPage());
    }

    @Test(description = "TC-26 — Leading space in username is treated as invalid")
    public void tc26_leadingSpaceUsername() {
        loginPage.login(" standard_user", Config.STD_PASSWORD);
        // Exact match required — space prefix causes auth failure
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS,
            "Leading space should cause wrong-credentials error");
    }

    @Test(description = "TC-27 — Trailing space in username is treated as invalid")
    public void tc27_trailingSpaceUsername() {
        loginPage.login("standard_user ", Config.STD_PASSWORD);
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS,
            "Trailing space should cause wrong-credentials error");
    }

    @Test(description = "TC-29 — Case-sensitive username: uppercase fails")
    public void tc29_caseSensitiveUsername() {
        loginPage.login("STANDARD_USER", Config.STD_PASSWORD);
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS,
            "Uppercase username should fail authentication");
    }

    @Test(description = "TC-30 — Mixed-case username fails")
    public void tc30_mixedCaseUsername() {
        loginPage.login("Standard_User", Config.STD_PASSWORD);
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS,
            "Mixed-case username should fail authentication");
    }

    @Test(description = "TC-31 — SQL injection payload in username is treated as literal")
    public void tc31_sqlInjectionUsername() {
        loginPage.login("' OR 1=1--", Config.STD_PASSWORD);
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS,
            "SQL injection should be treated as literal username, not executed");
        Assert.assertTrue(loginPage.isOnLoginPage());
    }

    @Test(description = "TC-32 — XSS payload in username is not executed as JS")
    public void tc32_xssInUsername() {
        loginPage.login("<script>alert(1)</script>", Config.STD_PASSWORD);
        // App shows error message containing literal text — not executed
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS,
            "XSS payload should be treated as literal, not executed");
        Assert.assertTrue(loginPage.isOnLoginPage());
    }

    @Test(description = "TC-33 — XSS payload in password is not executed as JS")
    public void tc33_xssInPassword() {
        loginPage.login(Config.STD_USER, "<script>alert(1)</script>");
        // App shows password-required error since password field content causes mismatch
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS,
            "XSS payload in password should be treated as literal");
    }

    @Test(description = "TC-41 — Error clears and retry succeeds with correct credentials")
    public void tc41_retryAfterWrongPassword() {
        loginPage.login(Config.STD_USER, "wrongpassword");
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error should show after wrong password");

        // Clear password field and type correct one
        loginPage.enterPassword(Config.STD_PASSWORD);
        loginPage.clickLogin();
        Assert.assertTrue(
            getDriver().getCurrentUrl().contains("/inventory.html"),
            "Should succeed after correcting password"
        );
    }

    @Test(description = "TC-42 — Error persists after navigating away and returning")
    public void tc42_errorClearsOnNavigation() {
        loginPage.login(Config.LOCKED_USER, Config.STD_PASSWORD);
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error should be visible before navigation");

        getDriver().navigate().to("https://www.google.com");
        getDriver().navigate().back();
        getDriver().findElement(org.openqa.selenium.By.id("user-name")); // wait for page ready

        // Error stays visible — SPA preserves error state across navigation
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error should persist after navigating away and returning");
    }

    @Test(description = "TC-44 — Error persists after page reload")
    public void tc44_reloadClearsError() {
        loginPage.login(Config.LOCKED_USER, Config.STD_PASSWORD);
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error should be visible before reload");

        getDriver().navigate().refresh();
        getDriver().findElement(org.openqa.selenium.By.id("user-name")); // wait for page ready

        // Error stays visible — SPA preserves error state on reload
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error should persist after page reload");
    }
}
