package com.saucedemo.login;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.Config;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class ValidLoginTests extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void initPage() {
        loginPage = new LoginPage(getDriver());
        loginPage.open();
    }

    private void waitForUrlContains(String fragment) {
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
            .until(d -> d.getCurrentUrl().contains(fragment));
    }

    @Test(description = "TC-01 — Standard user logs in successfully")
    public void tc01_standardUserLogin() {
        loginPage.login(Config.STD_USER, Config.STD_PASSWORD);
        waitForUrlContains("/inventory.html");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/inventory.html"));
    }

    @Test(description = "TC-02 — Visual user logs in successfully")
    public void tc02_visualUserLogin() {
        loginPage.login("visual_user", Config.STD_PASSWORD);
        waitForUrlContains("/inventory.html");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/inventory.html"));
    }

    @Test(description = "TC-03 — Error user logs in successfully")
    public void tc03_errorUserLogin() {
        loginPage.login("error_user", Config.STD_PASSWORD);
        waitForUrlContains("/inventory.html");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/inventory.html"));
    }

    @Test(description = "TC-04 — Performance glitch user logs in (may be slow)")
    public void tc04_performanceGlitchUserLogin() {
        loginPage.login("performance_glitch_user", Config.STD_PASSWORD);
        waitForUrlContains("/inventory.html");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/inventory.html"));
    }

    @Test(description = "TC-05 — Problem user logs in (known bugs post-login)")
    public void tc05_problemUserLogin() {
        loginPage.login("problem_user", Config.STD_PASSWORD);
        waitForUrlContains("/inventory.html");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/inventory.html"));
    }
}

