package com.qualityflow.android.pages;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public final class ProductsPage extends MenuPage {
    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final By TITLE = AppiumBy.xpath("//android.widget.TextView[@text='PRODUCTS']");
    private static final By BACKPACK_TITLE =
            AppiumBy.xpath("//android.widget.TextView[@text='Sauce Labs Backpack']");
    private static final By BACKPACK_PRICE =
            AppiumBy.xpath("//android.widget.TextView[@content-desc='test-Price' and @text='$29.99']");
    private static final By SORT_BUTTON = AppiumBy.accessibilityId("test-Modal Selector Button");
    private static final By PRODUCT_TITLES = AppiumBy.accessibilityId("test-Item title");
    private static final By PRODUCT_PRICES = AppiumBy.accessibilityId("test-Price");
    private static final By CART_BUTTON = AppiumBy.accessibilityId("test-Cart");
    private static final By CART_BADGE_COUNTS = AppiumBy.xpath(
            "//android.widget.TextView[@text='1' or @text='2' or @text='3' "
                    + "or @text='4' or @text='5' or @text='6']");

    public ProductsPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isVisible() {
        return !driver.findElements(TITLE).isEmpty();
    }

    public ProductsPage waitUntilVisible() {
        new WebDriverWait(driver, WAIT).until(ExpectedConditions.visibilityOfElementLocated(TITLE));
        return this;
    }

    public String title() {
        return driver.findElement(TITLE).getText();
    }

    public String backpackTitle() {
        return driver.findElement(BACKPACK_TITLE).getText();
    }

    public String backpackPrice() {
        return driver.findElement(BACKPACK_PRICE).getText();
    }

    public ProductDetailsPage openBackpackDetails() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(BACKPACK_TITLE))
                .click();
        return new ProductDetailsPage(driver);
    }

    public List<String> productTitles() {
        return driver.findElements(PRODUCT_TITLES).stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public List<BigDecimal> productPrices() {
        return driver.findElements(PRODUCT_PRICES).stream()
                .map(WebElement::getText)
                .map(ProductsPage::parsePrice)
                .collect(Collectors.toList());
    }

    public void waitForProductTitlesInOrder(Comparator<String> comparator) {
        new WebDriverWait(driver, WAIT)
                .until(ignored -> isOrdered(productTitles(), comparator));
    }

    public void waitForProductPricesInOrder(Comparator<BigDecimal> comparator) {
        new WebDriverWait(driver, WAIT)
                .until(ignored -> isOrdered(productPrices(), comparator));
    }

    public void selectSortOption(String option) {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(SORT_BUTTON))
                .click();
        By optionButton = AppiumBy.xpath("//android.widget.TextView[@text='" + option + "']");
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(optionButton))
                .click();
    }

    public boolean hasProductAction(String productName, String action) {
        return !driver.findElements(productActionButton(productName, action)).isEmpty();
    }

    public void addProduct(String productName) {
        clickProductAction(productName, "ADD TO CART");
    }

    public void removeProduct(String productName) {
        clickProductAction(productName, "REMOVE");
    }

    public int cartItemCount() {
        List<WebElement> badge = driver.findElements(CART_BADGE_COUNTS);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText().trim());
    }

    public CartPage openCart() {
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(CART_BUTTON))
                .click();
        return new CartPage(driver).waitUntilVisible();
    }

    private void clickProductAction(String productName, String action) {
        By button = productActionButton(productName, action);
        new WebDriverWait(driver, WAIT)
                .until(ExpectedConditions.elementToBeClickable(button))
                .click();
    }

    private static By productActionButton(String productName, String action) {
        return AppiumBy.xpath("//android.widget.TextView[@text='" + productName
                + "']/following::android.view.ViewGroup[@content-desc='test-" + action + "'][1]");
    }

    private static BigDecimal parsePrice(String value) {
        return new BigDecimal(value.replace("$", "").trim());
    }

    private static <T> boolean isOrdered(List<T> values, Comparator<? super T> comparator) {
        if (values.size() < 2) {
            return false;
        }
        List<T> ordered = new ArrayList<>(values);
        ordered.sort(comparator);
        return values.equals(ordered);
    }
}
