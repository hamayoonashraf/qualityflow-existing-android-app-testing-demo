package com.qualityflow.android.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public final class CheckoutInformationPage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By TITLE =
            AppiumBy.xpath("//android.widget.TextView[@text='CHECKOUT: INFORMATION']");
    private static final By FIRST_NAME = AppiumBy.accessibilityId("test-First Name");
    private static final By LAST_NAME = AppiumBy.accessibilityId("test-Last Name");
    private static final By POSTAL_CODE = AppiumBy.accessibilityId("test-Zip/Postal Code");
    private static final By ERROR_TEXT =
            AppiumBy.xpath("//android.widget.TextView[contains(@text,'is required')]");
    private static final By CONTINUE = AppiumBy.accessibilityId("test-CONTINUE");
    private static final By CANCEL = AppiumBy.accessibilityId("test-CANCEL");

    private final AndroidDriver driver;

    public CheckoutInformationPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public boolean isVisible() {
        return !driver.findElements(FIRST_NAME).isEmpty();
    }

    public CheckoutInformationPage waitUntilVisible() {
        new WebDriverWait(driver, WAIT).until(ExpectedConditions.visibilityOfElementLocated(TITLE));
        return this;
    }

    public void enterFirstName(String value) {
        enter(FIRST_NAME, value);
    }

    public void enterLastName(String value) {
        enter(LAST_NAME, value);
    }

    public void enterPostalCode(String value) {
        enter(POSTAL_CODE, value);
    }

    public void continueCheckout() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(CONTINUE))
                .click();
    }

    public String waitForError(String expectedText) {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.textToBePresentInElementLocated(ERROR_TEXT, expectedText));
        return driver.findElement(ERROR_TEXT).getText();
    }

    public ProductsPage cancel() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(CANCEL))
                .click();
        return new ProductsPage(driver).waitUntilVisible();
    }

    private void enter(By field, String value) {
        WebElement input = new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.visibilityOfElementLocated(field));
        input.clear();
        input.sendKeys(value);
    }
}
