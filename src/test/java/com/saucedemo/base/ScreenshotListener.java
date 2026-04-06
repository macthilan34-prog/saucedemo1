package com.saucedemo.base;

import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG ITestListener — captures a screenshot automatically
 * every time a test fails. Silently skips if the WebDriver session
 * is already dead.
 */
public class ScreenshotListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        Object testInstance = result.getInstance();
        if (testInstance instanceof BaseTest baseTest) {
            String testName = result.getMethod().getMethodName();
            try {
                baseTest.captureScreenshot(testName);
            } catch (Exception e) {
                System.err.println("[ScreenshotListener] Could not capture screenshot: " + e.getMessage());
            }
        }
    }
}

