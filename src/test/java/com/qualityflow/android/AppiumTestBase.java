package com.qualityflow.android;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;

import com.qualityflow.android.pages.LoginPage;
import com.qualityflow.android.pages.CartPage;
import com.qualityflow.android.pages.CheckoutCompletePage;
import com.qualityflow.android.pages.CheckoutInformationPage;
import com.qualityflow.android.pages.CheckoutOverviewPage;
import com.qualityflow.android.pages.ProductDetailsPage;
import com.qualityflow.android.pages.ProductsPage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public abstract class AppiumTestBase {
    private static final Duration SCREEN_WAIT = Duration.ofSeconds(20);

    protected AndroidDriver driver;

    @BeforeMethod(alwaysRun = true)
    @Parameters({"appiumServerUrl", "platformVersion", "deviceName", "appPackage", "appActivity"})
    public void startInstalledApp(
            String appiumServerUrl,
            String platformVersion,
            String deviceName,
            String appPackage,
            String appActivity) throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setPlatformVersion(platformVersion)
                .setDeviceName(deviceName)
                .setUdid(deviceName)
                .setAutomationName("UiAutomator2")
                .setAppPackage(appPackage)
                .setAppActivity(appActivity)
                .setNoReset(true);

        URL serverUrl = URI.create(appiumServerUrl).toURL();
        driver = new AndroidDriver(serverUrl, options);
        try {
            ensureLoginScreen();
        } catch (RuntimeException exception) {
            try {
                driver.quit();
            } catch (RuntimeException closeException) {
                exception.addSuppressed(closeException);
            } finally {
                driver = null;
            }
            throw exception;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void returnToLoginAndCloseSession() {
        if (driver == null) {
            return;
        }

        try {
            if (!new LoginPage(driver).isVisible()) {
                ProductsPage productsPage = restoreProductsPage();
                productsPage.openSettings().logout();
            }
        } finally {
            driver.quit();
            driver = null;
        }
    }

    private void ensureLoginScreen() {
        LoginPage loginPage = new LoginPage(driver);
        ProductsPage productsPage = new ProductsPage(driver);
        ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
        CartPage cartPage = new CartPage(driver);
        CheckoutInformationPage checkoutInformationPage = new CheckoutInformationPage(driver);
        CheckoutOverviewPage checkoutOverviewPage = new CheckoutOverviewPage(driver);
        CheckoutCompletePage checkoutCompletePage = new CheckoutCompletePage(driver);

        new WebDriverWait(driver, SCREEN_WAIT)
                .until(ignored -> loginPage.isVisible()
                        || productsPage.isVisible()
                        || detailsPage.isVisible()
                        || cartPage.isVisible()
                        || checkoutInformationPage.isVisible()
                        || checkoutOverviewPage.isVisible()
                        || checkoutCompletePage.isVisible());

        if (!loginPage.isVisible()) {
            restoreProductsPage().openSettings().logout();
        }

        loginPage.waitUntilVisible().clearInputs();
    }

    protected final ProductsPage restoreProductsPage() {
        CheckoutCompletePage completePage = new CheckoutCompletePage(driver);
        if (completePage.isVisible()) {
            return completePage.backToProducts();
        }

        CheckoutOverviewPage overviewPage = new CheckoutOverviewPage(driver);
        if (overviewPage.isVisible()) {
            overviewPage.cancel();
        }

        CheckoutInformationPage informationPage = new CheckoutInformationPage(driver);
        if (informationPage.isVisible()) {
            informationPage.cancel();
        }

        CartPage cartPage = new CartPage(driver);
        if (cartPage.isVisible()) {
            return cartPage.continueShopping();
        }

        ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
        if (detailsPage.isVisible()) {
            return detailsPage.returnToProducts();
        }

        ProductsPage productsPage = new ProductsPage(driver);
        if (productsPage.isVisible()) {
            return productsPage;
        }
        throw new IllegalStateException("App is not on a supported test screen.");
    }
}
