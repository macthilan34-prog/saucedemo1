package com.saucedemo.login;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.Config;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.*;

public class SessionTests extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void initPage() {
        loginPage = new LoginPage(getDriver());
        loginPage.open();
    }

    private void loginAsStandard() {
        loginPage.login(Config.STD_USER, Config.STD_PASSWORD);
    }

    @Test(description = "TC-18 — Login persists after page refresh")
    public void tc18_sessionPersistsOnRefresh() {
        loginAsStandard();
        getDriver().navigate().refresh();
        Assert.assertTrue(
            getDriver().getCurrentUrl().contains("/inventory.html"),
            "Should still be on inventory after reload"
        );
    }

    @Test(description = "TC-19 — Logout clears session, can't access inventory")
    public void tc19_logoutClearsSession() {
        loginAsStandard();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/inventory.html"));

        // Click burger menu then logout
        WebElement burger = getDriver().findElement(By.id("react-burger-menu-btn"));
        burger.click();
        WebDriverWait wait = new WebDriverWait(getDriver(), java.time.Duration.ofSeconds(3));
        WebElement logout = wait.until(
            ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))
        );
        logout.click();

        Assert.assertTrue(getDriver().getCurrentUrl().equals(Config.BASE_URL + "/"),
            "Should redirect to login after logout");
    }

    @Test(description = "TC-20 — Direct inventory URL redirects to login when not authenticated")
    public void tc20_directInventoryRedirects() {
        // Open fresh session (no cookies)
        getDriver().manage().deleteAllCookies();
        getDriver().get(Config.BASE_URL + "/inventory.html");
        Assert.assertTrue(
            getDriver().getCurrentUrl().equals(Config.BASE_URL + "/"),
            "Unauthenticated inventory access should redirect to login"
        );
    }

    @Test(description = "TC-43 — Forward button after logout stays on login")
    public void tc43_forwardAfterLogoutStaysOnLogin() {
        loginAsStandard();
        WebElement burger = getDriver().findElement(By.id("react-burger-menu-btn"));
        burger.click();
        WebDriverWait wait = new WebDriverWait(getDriver(), java.time.Duration.ofSeconds(3));
        WebElement logout = wait.until(
            ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))
        );
        logout.click();

        getDriver().navigate().back();  // back to inventory
        getDriver().navigate().forward(); // forward — should stay on login

        Assert.assertEquals(
            getDriver().getCurrentUrl(),
            Config.BASE_URL + "/",
            "Forward after logout should keep user on login page"
        );
    }
}
