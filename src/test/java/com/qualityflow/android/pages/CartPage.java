package com.qualityflow.android.pages;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public final class CartPage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By TITLE = AppiumBy.xpath("//android.widget.TextView[@text='YOUR CART']");
    private static final By ITEM_TITLES =
            AppiumBy.xpath("//android.widget.TextView[starts-with(@text,'Sauce Labs ')]");
    private static final By ITEM_PRICES =
            AppiumBy.xpath("//android.widget.TextView[starts-with(@text,'$')]");
    private static final By ITEM_QUANTITIES = AppiumBy.xpath("//android.widget.TextView[@text='1']");
    private static final By CONTINUE_SHOPPING =
            AppiumBy.accessibilityId("test-CONTINUE SHOPPING");
    private static final By CHECKOUT = AppiumBy.accessibilityId("test-CHECKOUT");

    private final AndroidDriver driver;

    public CartPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public boolean isVisible() {
        return !driver.findElements(TITLE).isEmpty();
    }

    public CartPage waitUntilVisible() {
        new WebDriverWait(driver, WAIT).until(ExpectedConditions.visibilityOfElementLocated(TITLE));
        return this;
    }

    public CartPage waitForItemCount(int expectedCount) {
        new WebDriverWait(driver, WAIT)
                .until(ignored -> driver.findElements(ITEM_TITLES).size() == expectedCount);
        return this;
    }

    public List<String> itemTitles() {
        return driver.findElements(ITEM_TITLES).stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public List<String> itemPrices() {
        return driver.findElements(ITEM_PRICES).stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public List<String> itemQuantities() {
        return driver.findElements(ITEM_QUANTITIES).stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public ProductsPage continueShopping() {
        scrollToBottom();
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(CONTINUE_SHOPPING))
                .click();
        return new ProductsPage(driver).waitUntilVisible();
    }

    public CheckoutInformationPage checkout() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(CHECKOUT))
                .click();
        return new CheckoutInformationPage(driver).waitUntilVisible();
    }

    private void scrollToBottom() {
        driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollToEnd(5)"));
    }
}
