package com.qualityflow.android.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public final class ProductDetailsPage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By TITLE =
            AppiumBy.xpath("//android.widget.TextView[@text='Sauce Labs Backpack']");
    private static final By DESCRIPTION =
            AppiumBy.xpath("//android.widget.TextView[contains(@text,'carry.allTheThings()')]");
    private static final By BACK_TO_PRODUCTS = AppiumBy.accessibilityId("test-BACK TO PRODUCTS");

    private final AndroidDriver driver;

    public ProductDetailsPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public boolean isVisible() {
        return !driver.findElements(BACK_TO_PRODUCTS).isEmpty();
    }

    public ProductDetailsPage waitUntilVisible() {
        new WebDriverWait(driver, WAIT).until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION));
        return this;
    }

    public String title() {
        return driver.findElement(TITLE).getText();
    }

    public String description() {
        return driver.findElement(DESCRIPTION).getText();
    }

    public ProductsPage returnToProducts() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(BACK_TO_PRODUCTS))
                .click();
        return new ProductsPage(driver).waitUntilVisible();
    }
}
