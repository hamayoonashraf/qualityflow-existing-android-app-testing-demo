package com.qualityflow.android.pages;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public final class CheckoutOverviewPage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By TITLE =
            AppiumBy.xpath("//android.widget.TextView[@text='CHECKOUT: OVERVIEW']");
    private static final By ITEM_TITLES =
            AppiumBy.xpath("//android.widget.TextView[starts-with(@text,'Sauce Labs ')]");
    private static final By ITEM_PRICES =
            AppiumBy.xpath("//android.widget.TextView[starts-with(@text,'$')]");
    private static final By ITEM_TOTAL =
            AppiumBy.xpath("//android.widget.TextView[starts-with(@text,'Item total:')]");
    private static final By TAX =
            AppiumBy.xpath("//android.widget.TextView[starts-with(@text,'Tax:')]");
    private static final By TOTAL =
            AppiumBy.xpath("//android.widget.TextView[starts-with(@text,'Total:')]");
    private static final By FINISH = AppiumBy.accessibilityId("test-FINISH");
    private static final By CANCEL = AppiumBy.accessibilityId("test-CANCEL");

    private final AndroidDriver driver;

    public CheckoutOverviewPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public boolean isVisible() {
        return !driver.findElements(TITLE).isEmpty();
    }

    public CheckoutOverviewPage waitUntilVisible() {
        new WebDriverWait(driver, WAIT).until(ExpectedConditions.visibilityOfElementLocated(TITLE));
        return this;
    }

    public CheckoutOverviewPage waitForItemCount(int expectedCount) {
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

    public BigDecimal itemTotal() {
        return summaryAmount(ITEM_TOTAL);
    }

    public BigDecimal tax() {
        return summaryAmount(TAX);
    }

    public BigDecimal total() {
        return summaryAmount(TOTAL);
    }

    public CheckoutCompletePage finish() {
        scrollToBottom();
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(FINISH))
                .click();
        return new CheckoutCompletePage(driver).waitUntilVisible();
    }

    public CartPage cancel() {
        scrollToBottom();
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(CANCEL))
                .click();
        return new CartPage(driver).waitUntilVisible();
    }

    private BigDecimal summaryAmount(By line) {
        String text = driver.findElement(line).getText();
        int currencyIndex = text.lastIndexOf('$');
        if (currencyIndex < 0) {
            throw new IllegalStateException("Checkout summary does not contain a currency amount.");
        }
        return new BigDecimal(text.substring(currencyIndex + 1).trim());
    }

    private void scrollToBottom() {
        driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollToEnd(5)"));
    }
}
