package com.qualityflow.android;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.qualityflow.android.data.CredentialLoader;
import com.qualityflow.android.data.LoginCaseData;
import com.qualityflow.android.data.LoginCaseDataLoader;
import com.qualityflow.android.pages.CartPage;
import com.qualityflow.android.pages.CheckoutCompletePage;
import com.qualityflow.android.pages.CheckoutInformationPage;
import com.qualityflow.android.pages.CheckoutOverviewPage;
import com.qualityflow.android.pages.LoginPage;
import com.qualityflow.android.pages.ProductsPage;

public class ShoppingTests extends AppiumTestBase {
    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BACKPACK_PRICE = "$29.99";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";
    private static final String BIKE_LIGHT_PRICE = "$9.99";
    private static final String NAME_ASCENDING = "Name (A to Z)";
    private static final String NAME_DESCENDING = "Name (Z to A)";
    private static final String PRICE_ASCENDING = "Price (low to high)";
    private static final String PRICE_DESCENDING = "Price (high to low)";

    private CredentialLoader.Credentials validCredentials;

    @BeforeClass(alwaysRun = true)
    public void validateShoppingCaseData() throws IOException {
        requireValidCase("TC-006", "inventory_sort");
        requireValidCase("TC-008", "cart_add_remove");
        requireValidCase("TC-009", "cart_contents_navigation");
        requireValidCase("TC-010", "checkout_required_fields");
        requireValidCase("TC-011", "checkout_complete");
        validCredentials = CredentialLoader.load("validUser");
    }

    @Test
    public void sortsProductsByNameAndPrice() {
        ProductsPage productsPage = loginWithValidCredentials();

        try {
            productsPage.selectSortOption(NAME_ASCENDING);
            productsPage.waitForProductTitlesInOrder(String.CASE_INSENSITIVE_ORDER);

            productsPage.selectSortOption(NAME_DESCENDING);
            productsPage.waitForProductTitlesInOrder(String.CASE_INSENSITIVE_ORDER.reversed());

            productsPage.selectSortOption(PRICE_ASCENDING);
            productsPage.waitForProductPricesInOrder(Comparator.naturalOrder());

            productsPage.selectSortOption(PRICE_DESCENDING);
            productsPage.waitForProductPricesInOrder(Comparator.reverseOrder());
        } finally {
            productsPage.selectSortOption(NAME_ASCENDING);
            productsPage.waitForProductTitlesInOrder(String.CASE_INSENSITIVE_ORDER);
        }
    }

    @Test
    public void addsAndRemovesProductFromCart() {
        ProductsPage productsPage = loginWithValidCredentials();
        Assert.assertEquals(productsPage.cartItemCount(), 0,
                "The cart must be empty before this case starts.");

        boolean backpackMayBeInCart = true;
        try {
            productsPage.addProduct(BACKPACK);
            Assert.assertEquals(productsPage.cartItemCount(), 1);
            Assert.assertTrue(productsPage.hasProductAction(BACKPACK, "REMOVE"),
                    "The Backpack action should change to Remove.");

            productsPage.removeProduct(BACKPACK);
            backpackMayBeInCart = false;
            Assert.assertEquals(productsPage.cartItemCount(), 0);
            Assert.assertTrue(productsPage.hasProductAction(BACKPACK, "ADD TO CART"),
                    "The Backpack action should return to Add to Cart.");
        } finally {
            if (backpackMayBeInCart && productsPage.hasProductAction(BACKPACK, "REMOVE")) {
                productsPage.removeProduct(BACKPACK);
            }
        }
    }

    @Test
    public void verifiesCartContentsAndShoppingNavigation() {
        ProductsPage productsPage = loginWithValidCredentials();
        Assert.assertEquals(productsPage.cartItemCount(), 0,
                "The cart must be empty before this case starts.");

        boolean backpackMayBeInCart = true;
        boolean bikeLightMayBeInCart = true;
        try {
            productsPage.addProduct(BACKPACK);
            productsPage.addProduct(BIKE_LIGHT);
            Assert.assertEquals(productsPage.cartItemCount(), 2);

            CartPage cartPage = productsPage.openCart().waitForItemCount(2);
            Assert.assertEquals(
                    new HashSet<>(cartPage.itemTitles()),
                    Set.of(BACKPACK, BIKE_LIGHT));
            Assert.assertEquals(
                    new HashSet<>(cartPage.itemPrices()),
                    Set.of(BACKPACK_PRICE, BIKE_LIGHT_PRICE));
            Assert.assertEquals(cartPage.itemQuantities(), List.of("1", "1"));

            ProductsPage returnedPage = cartPage.continueShopping();
            Assert.assertEquals(returnedPage.cartItemCount(), 2,
                    "Selected cart items should remain after returning to Products.");
        } finally {
            ProductsPage cleanupPage = restoreProductsPage();
            if (backpackMayBeInCart && cleanupPage.hasProductAction(BACKPACK, "REMOVE")) {
                cleanupPage.removeProduct(BACKPACK);
            }
            if (bikeLightMayBeInCart && cleanupPage.hasProductAction(BIKE_LIGHT, "REMOVE")) {
                cleanupPage.removeProduct(BIKE_LIGHT);
            }
        }
    }

    @Test
    public void requiresCheckoutInformationBeforeContinuing() {
        ProductsPage productsPage = loginWithValidCredentials();
        Assert.assertEquals(productsPage.cartItemCount(), 0,
                "The cart must be empty before this case starts.");

        boolean backpackMayBeInCart = true;
        try {
            productsPage.addProduct(BACKPACK);
            CheckoutInformationPage checkoutPage = productsPage.openCart().checkout();

            checkoutPage.continueCheckout();
            Assert.assertEquals(checkoutPage.waitForError("First Name is required"),
                    "First Name is required");

            checkoutPage.enterFirstName("Quality");
            checkoutPage.continueCheckout();
            Assert.assertEquals(checkoutPage.waitForError("Last Name is required"),
                    "Last Name is required");

            checkoutPage.enterLastName("Flow");
            checkoutPage.continueCheckout();
            Assert.assertEquals(checkoutPage.waitForError("Postal Code is required"),
                    "Postal Code is required");
        } finally {
            ProductsPage cleanupPage = restoreProductsPage();
            if (backpackMayBeInCart && cleanupPage.hasProductAction(BACKPACK, "REMOVE")) {
                cleanupPage.removeProduct(BACKPACK);
            }
        }
    }

    @Test
    public void completesDemoCheckoutWithExpectedSummary() {
        ProductsPage productsPage = loginWithValidCredentials();
        Assert.assertEquals(productsPage.cartItemCount(), 0,
                "The cart must be empty before this case starts.");

        boolean backpackMayBeInCart = true;
        Throwable testFailure = null;
        try {
            productsPage.addProduct(BACKPACK);
            CheckoutInformationPage checkoutPage = productsPage.openCart().checkout();
            checkoutPage.enterFirstName("Quality");
            checkoutPage.enterLastName("Flow");
            checkoutPage.enterPostalCode("00000");
            checkoutPage.continueCheckout();

            CheckoutOverviewPage overviewPage =
                    new CheckoutOverviewPage(driver).waitUntilVisible().waitForItemCount(1);
            Assert.assertEquals(overviewPage.itemTitles(), List.of(BACKPACK));
            Assert.assertEquals(overviewPage.itemPrices(), List.of(BACKPACK_PRICE));

            BigDecimal itemTotal = overviewPage.itemTotal();
            BigDecimal tax = overviewPage.tax();
            BigDecimal total = overviewPage.total();
            Assert.assertEquals(itemTotal, new BigDecimal("29.99"));
            Assert.assertTrue(tax.signum() >= 0, "Tax should not be negative.");
            Assert.assertEquals(total.compareTo(itemTotal.add(tax)), 0,
                    "The order total should equal the item total plus tax.");

            CheckoutCompletePage completePage = overviewPage.finish();
            ProductsPage returnedPage = completePage.backToProducts();
            Assert.assertEquals(returnedPage.cartItemCount(), 0,
                    "The completed demo order should clear the cart.");
        } catch (RuntimeException | AssertionError failure) {
            testFailure = failure;
            throw failure;
        } finally {
            try {
                ProductsPage cleanupPage = restoreProductsPage();
                if (backpackMayBeInCart && cleanupPage.hasProductAction(BACKPACK, "REMOVE")) {
                    cleanupPage.removeProduct(BACKPACK);
                }
            } catch (RuntimeException | AssertionError cleanupFailure) {
                if (testFailure == null) {
                    throw cleanupFailure;
                }
                testFailure.addSuppressed(cleanupFailure);
            }
        }
    }

    private ProductsPage loginWithValidCredentials() {
        new LoginPage(driver).submit(validCredentials.username(), validCredentials.password());
        return new ProductsPage(driver).waitUntilVisible();
    }

    private static void requireValidCase(String caseId, String expectedScenario) throws IOException {
        LoginCaseData caseData = LoginCaseDataLoader.load(caseId);
        if (!expectedScenario.equals(caseData.scenario())
                || !"validUser".equals(caseData.credentialKey())) {
            throw new IllegalStateException("Shopping CSV scenarios do not match the approved case IDs.");
        }
    }

}
