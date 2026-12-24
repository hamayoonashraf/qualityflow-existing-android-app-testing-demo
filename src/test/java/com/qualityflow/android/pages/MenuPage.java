package com.qualityflow.android.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public class MenuPage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By MENU_BUTTON = AppiumBy.accessibilityId("test-Menu");

    protected final AndroidDriver driver;

    public MenuPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public SettingsPage openSettings() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(MENU_BUTTON))
                .click();
        return new SettingsPage(driver);
    }
}
