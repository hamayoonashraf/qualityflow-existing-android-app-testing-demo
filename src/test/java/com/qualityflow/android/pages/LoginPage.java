package com.qualityflow.android.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public final class LoginPage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By USERNAME = AppiumBy.accessibilityId("test-Username");
    private static final By PASSWORD = AppiumBy.accessibilityId("test-Password");
    private static final By LOGIN_BUTTON = AppiumBy.accessibilityId("test-LOGIN");
    private static final By ERROR_TEXT = AppiumBy.xpath(
            "//android.widget.TextView[@text=\"Username and password do not match any user in this service.\"]");

    private final AndroidDriver driver;

    public LoginPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public boolean isVisible() {
        return !driver.findElements(USERNAME).isEmpty();
    }

    public LoginPage waitUntilVisible() {
        new WebDriverWait(driver, WAIT).until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        return this;
    }

    public LoginPage clearInputs() {
        waitUntilVisible();
        driver.findElement(USERNAME).clear();
        driver.findElement(PASSWORD).clear();
        return this;
    }

    public void submit(String username, String password) {
        waitUntilVisible();
        WebElement usernameField = driver.findElement(USERNAME);
        WebElement passwordField = driver.findElement(PASSWORD);
        usernameField.clear();
        usernameField.sendKeys(username);
        passwordField.clear();
        passwordField.sendKeys(password);
        driver.findElement(LOGIN_BUTTON).click();
    }

    public LoginPage waitForError() {
        new WebDriverWait(driver, WAIT).until(ExpectedConditions.visibilityOfElementLocated(ERROR_TEXT));
        return this;
    }

    public String errorText() {
        return driver.findElement(ERROR_TEXT).getText();
    }
}
