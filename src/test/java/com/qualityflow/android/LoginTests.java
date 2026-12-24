package com.qualityflow.android;

import java.io.IOException;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.qualityflow.android.data.CredentialLoader;
import com.qualityflow.android.data.LoginCaseData;
import com.qualityflow.android.data.LoginCaseDataLoader;
import com.qualityflow.android.pages.LoginPage;
import com.qualityflow.android.pages.ProductDetailsPage;
import com.qualityflow.android.pages.ProductsPage;

public class LoginTests extends AppiumTestBase {
    private static final String PRODUCTS_TITLE = "PRODUCTS";
    private static final String INVALID_LOGIN_ERROR =
            "Username and password do not match any user in this service.";
    private static final String BACKPACK_TITLE = "Sauce Labs Backpack";
    private static final String BACKPACK_PRICE = "$29.99";
    private static final String BACKPACK_DESCRIPTION =
            "carry.allTheThings() with the sleek, streamlined Sly Pack that melds uncompromising style "
                    + "with unequaled laptop and tablet protection.";

    private LoginCaseData validLoginData;
    private LoginCaseData invalidUsernameData;
    private LoginCaseData invalidPasswordData;
    private LoginCaseData productListData;
    private LoginCaseData productDetailsData;
    private CredentialLoader.Credentials validCredentials;
    private CredentialLoader.Credentials invalidUsernameCredentials;
    private CredentialLoader.Credentials invalidPasswordCredentials;

    @BeforeClass(alwaysRun = true)
    public void validateAndLoadSyntheticInputs() throws IOException {
        validLoginData = LoginCaseDataLoader.load("TC-001");
        invalidUsernameData = LoginCaseDataLoader.load("TC-002");
        invalidPasswordData = LoginCaseDataLoader.load("TC-003");
        productListData = LoginCaseDataLoader.load("TC-004");
        productDetailsData = LoginCaseDataLoader.load("TC-005");
        if (!"valid_login".equals(validLoginData.scenario())
                || !"validUser".equals(validLoginData.credentialKey())
                || !"invalid_username".equals(invalidUsernameData.scenario())
                || !"invalidUser".equals(invalidUsernameData.credentialKey())
                || !"invalid_password".equals(invalidPasswordData.scenario())
                || !"invalidPassword".equals(invalidPasswordData.credentialKey())
                || !"product_list_backpack".equals(productListData.scenario())
                || !"validUser".equals(productListData.credentialKey())
                || !"product_details_backpack".equals(productDetailsData.scenario())
                || !"validUser".equals(productDetailsData.credentialKey())) {
            throw new IllegalStateException("Login CSV scenarios do not match the approved case IDs.");
        }

        validCredentials = CredentialLoader.load(validLoginData.credentialKey());
        invalidUsernameCredentials = CredentialLoader.load(invalidUsernameData.credentialKey());
        invalidPasswordCredentials = CredentialLoader.load(invalidPasswordData.credentialKey());
    }

    @Test
    public void validLoginOpensProducts() {
        // 1. What: Submit the valid synthetic demo-user credentials.
        // 1. Why: Verify the approved successful-login behavior.
        // 1. Expected: The Products screen is displayed.
        new LoginPage(driver).submit(validCredentials.username(), validCredentials.password());

        ProductsPage productsPage = new ProductsPage(driver).waitUntilVisible();
        Assert.assertEquals(productsPage.title(), PRODUCTS_TITLE);
    }

    @Test
    public void invalidUsernameShowsLoginError() {
        // 1. What: Submit the selected invalid-username scenario.
        // 1. Why: Verify invalid credentials do not grant access.
        // 1. Expected: The login error is visible and Products is not opened.
        LoginPage loginPage = new LoginPage(driver);
        loginPage.submit(
                invalidUsernameCredentials.username(),
                invalidUsernameCredentials.password());

        Assert.assertEquals(loginPage.waitForError().errorText(), INVALID_LOGIN_ERROR);
        Assert.assertFalse(new ProductsPage(driver).isVisible(),
                "Invalid username must not open the Products screen.");
    }

    @Test
    public void invalidPasswordShowsLoginError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.submit(
                invalidPasswordCredentials.username(),
                invalidPasswordCredentials.password());

        Assert.assertEquals(loginPage.waitForError().errorText(), INVALID_LOGIN_ERROR);
        Assert.assertFalse(new ProductsPage(driver).isVisible(),
                "Invalid password must not open the Products screen.");
    }

    @Test
    public void validatesBackpackOnProductsPage() {
        ProductsPage productsPage = loginWithValidCredentials();
        SoftAssert assertions = new SoftAssert();

        assertions.assertEquals(productsPage.backpackTitle(), BACKPACK_TITLE);
        assertions.assertEquals(productsPage.backpackPrice(), BACKPACK_PRICE);
        assertions.assertAll();
    }

    @Test
    public void validatesBackpackDetailsAndReturnsToProducts() {
        ProductsPage productsPage = loginWithValidCredentials();
        ProductDetailsPage detailsPage = productsPage.openBackpackDetails().waitUntilVisible();
        SoftAssert assertions = new SoftAssert();

        assertions.assertEquals(detailsPage.title(), BACKPACK_TITLE);
        assertions.assertEquals(detailsPage.description(), BACKPACK_DESCRIPTION);

        ProductsPage returnedPage = detailsPage.returnToProducts();
        assertions.assertEquals(returnedPage.title(), PRODUCTS_TITLE);
        assertions.assertAll();
    }

    private ProductsPage loginWithValidCredentials() {
        new LoginPage(driver).submit(validCredentials.username(), validCredentials.password());
        return new ProductsPage(driver).waitUntilVisible();
    }
}
