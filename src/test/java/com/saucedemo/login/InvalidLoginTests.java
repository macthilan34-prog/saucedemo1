package com.saucedemo.login;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.Config;
import org.testng.Assert;
import org.testng.annotations.*;

public class InvalidLoginTests extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void initPage() {
        loginPage = new LoginPage(getDriver());
        loginPage.open();
    }

    @Test(description = "TC-06 — Wrong password shows sadface error")
    public void tc06_wrongPassword() {
        loginPage.login(Config.STD_USER, "wrongpassword");
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS,
            "Error message should match expected text");
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error container should be visible");
        Assert.assertTrue(loginPage.isOnLoginPage(),
            "Should stay on login page after failed login");
    }

    @Test(description = "TC-07 — Non-existent user shows sadface error")
    public void tc07_nonexistentUser() {
        loginPage.login("fake_user", Config.STD_PASSWORD);
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_WRONG_CREDS);
        Assert.assertTrue(loginPage.isErrorDisplayed());
    }

    @Test(description = "TC-08 — Empty username shows 'Username is required'")
    public void tc08_emptyUsername() {
        loginPage.enterPassword(Config.STD_PASSWORD);
        loginPage.clickLogin();
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_USER_REQUIRED);
        Assert.assertTrue(loginPage.isErrorDisplayed());
    }

    @Test(description = "TC-09 — Empty password shows 'Password is required'")
    public void tc09_emptyPassword() {
        loginPage.enterUsername(Config.STD_USER);
        loginPage.clickLogin();
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_PASS_REQUIRED);
        Assert.assertTrue(loginPage.isErrorDisplayed());
    }

    @Test(description = "TC-10 — Both fields empty shows 'Username is required'")
    public void tc10_bothFieldsEmpty() {
        loginPage.clickLogin();
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_USER_REQUIRED);
        Assert.assertTrue(loginPage.isErrorDisplayed());
    }

    @Test(description = "TC-11 — Locked-out user shows locked-out error")
    public void tc11_lockedOutUser() {
        loginPage.login(Config.LOCKED_USER, Config.STD_PASSWORD);
        Assert.assertEquals(loginPage.getErrorMessage(), Config.ERR_LOCKED_OUT);
        Assert.assertTrue(loginPage.isErrorDisplayed());
        Assert.assertTrue(loginPage.isOnLoginPage());
    }
}
