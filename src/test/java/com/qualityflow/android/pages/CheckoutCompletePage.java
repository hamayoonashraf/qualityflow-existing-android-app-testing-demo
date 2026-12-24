package com.qualityflow.android.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public final class CheckoutCompletePage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By BACK_HOME = AppiumBy.accessibilityId("test-BACK HOME");

    private final AndroidDriver driver;

    public CheckoutCompletePage(AndroidDriver driver) {
        this.driver = driver;
    }

    public boolean isVisible() {
        return !driver.findElements(BACK_HOME).isEmpty();
    }

    public CheckoutCompletePage waitUntilVisible() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.visibilityOfElementLocated(BACK_HOME));
        return this;
    }

    public ProductsPage backToProducts() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(BACK_HOME))
                .click();
        return new ProductsPage(driver).waitUntilVisible();
    }
}
