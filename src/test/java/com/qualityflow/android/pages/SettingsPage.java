package com.qualityflow.android.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public final class SettingsPage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By LOGOUT_BUTTON = AppiumBy.accessibilityId("test-LOGOUT");

    private final AndroidDriver driver;

    public SettingsPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public LoginPage logout() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(LOGOUT_BUTTON))
                .click();
        return new LoginPage(driver).waitUntilVisible();
    }
}
