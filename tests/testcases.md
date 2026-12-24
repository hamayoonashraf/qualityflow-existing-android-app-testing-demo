# Test Cases — demo-andriod-existing-app-testing

## Scope and prerequisites

These are ten native Android UI cases driven by Java, TestNG, and Appium. They use the already-installed `com.swaglabsmobileapp` package on `emulator-5554`; no APK installation, app-data reset, emulator restart, or Appium restart is part of the suite. Appium and the emulator must already be available.

Set `QUALITYFLOW_CREDENTIALS_FILE` locally to the approved read-only reference file:

`C:\Users\Hamayoon\eclipse-workspace\TDDFramework_1_Mobile_Automation_Original\src\test\resources\data\loginUsers.json`

The file is read at runtime. Credential values are not copied into this project or printed by its test code. The observed Appium server logs request bodies at `info`; its sensitivity wrapper does not establish redaction for this client, and no effective log filter was verified. The user approved the existing five-case suite and accepted possible synthetic-credential exposure in local logs. The five approved shopping cases have now been compiled and executed; see their results below and in the test report. Logs must not be displayed or uploaded. Treat local Appium and test logs as sensitive. The user confirmed the app-configured Sauce demo login destination is authorized; static APK inspection did not identify its exact endpoint.

Scenario inputs are in [`data/login-cases.csv`](../data/login-cases.csv). It maps each stable case ID to a scenario and a key in the external credential JSON. Expected assertions remain in the Java tests. The loader rejects missing columns, malformed row widths, blank values, duplicate IDs, and missing case IDs.

## Cases

### TC-001 — Valid demo login opens Products

- **Purpose:** Verify that the valid synthetic demo account reaches Products.
- **Category:** Positive / happy path.
- **Prerequisites:** App installed; emulator and Appium already running; login screen available; credential source configured; app-configured Sauce demo login destination authorized.
- **Synthetic input:** `data/login-cases.csv`, row `TC-001`, credential key `validUser` in the external read-only JSON. Values are intentionally not reproduced here.
- **Steps:**
  1. Validate the scenario CSV and external credential source before creating an Appium session.
  2. Start a session against the installed package without an APK-install capability.
  3. Ensure the login screen is visible, clear any prior form values, and submit the `validUser` credential.
  4. Verify the Products title is `PRODUCTS`.
  5. Use Menu → Settings → Logout to restore the login screen.
- **Expected result:** Products is visible after login; logout returns to login.
- **Automated test:** [`LoginTests.validLoginOpensProducts`](../src/test/java/com/qualityflow/android/LoginTests.java).

### TC-002 — Invalid username is rejected

- **Purpose:** Verify that an invalid username does not grant access.
- **Category:** Negative / invalid credentials.
- **Prerequisites:** Same as TC-001; test setup begins at the login screen.
- **Synthetic input:** `data/login-cases.csv`, row `TC-002`, credential key `invalidUser` in the external read-only JSON. Values are intentionally not reproduced here.
- **Steps:**
  1. Validate the scenario CSV and external credential source before creating an Appium session.
  2. Start a session against the installed package without an APK-install capability.
  3. Ensure the login screen is visible, clear any prior form values, and submit the `invalidUser` credential.
  4. Verify the error text is `Username and password do not match any user in this service.`
  5. Verify the Products screen is not visible.
- **Expected result:** The login error is visible and Products is not opened. This assertion passed in the latest approved run.
- **Automated test:** [`LoginTests.invalidUsernameShowsLoginError`](../src/test/java/com/qualityflow/android/LoginTests.java).

### TC-003 — Invalid password is rejected

- **Purpose:** Verify that an invalid password does not grant access.
- **Category:** Negative / invalid credentials.
- **Prerequisites:** Same as TC-001; each test starts from the login screen.
- **Synthetic input:** `data/login-cases.csv`, row `TC-003`, credential key `invalidPassword` in the external read-only JSON. Values are intentionally not reproduced here.
- **Steps:** Submit the invalid-password credentials and verify the standard login error; verify Products is not visible.
- **Expected result:** The login error is visible and Products is not opened.
- **Reference equivalent:** `LoginTests.invalidPassword`.
- **Automated test:** [`LoginTests.invalidPasswordShowsLoginError`](../src/test/java/com/qualityflow/android/LoginTests.java).

### TC-004 — Backpack details are correct on Products

- **Purpose:** Verify the Sauce Labs Backpack listing on the Products screen.
- **Category:** Product content / listing.
- **Prerequisites:** Same as TC-001; the test logs in with the valid synthetic demo account.
- **Synthetic input:** `data/login-cases.csv`, row `TC-004`, credential key `validUser`. Values are intentionally not reproduced here.
- **Steps:** Log in, then verify the Backpack name and price.
- **Expected result:** The listing shows `Sauce Labs Backpack` at `$29.99`.
- **Reference equivalent:** `ProductTests.validateProductOnProductsPage`.
- **Automated test:** [`LoginTests.validatesBackpackOnProductsPage`](../src/test/java/com/qualityflow/android/LoginTests.java).

### TC-005 — Backpack details page content and return navigation

- **Purpose:** Verify Backpack details and the return-to-Products control.
- **Category:** Product content / navigation.
- **Prerequisites:** Same as TC-001; the test logs in with the valid synthetic demo account.
- **Synthetic input:** `data/login-cases.csv`, row `TC-005`, credential key `validUser`. Values are intentionally not reproduced here.
- **Steps:** Log in, open the Backpack listing, verify the product name and description, and return to Products.
- **Expected result:** Details show `Sauce Labs Backpack` and the expected description; the return control displays Products again.
- **Reference equivalent:** `ProductTests.validateProductOnProductDetailsPage`.
- **Automated test:** [`LoginTests.validatesBackpackDetailsAndReturnsToProducts`](../src/test/java/com/qualityflow/android/LoginTests.java).

### TC-006 — Sort the product inventory

- **Purpose:** Verify all four inventory sort options.
- **Category:** Product listing / sorting.
- **Prerequisites:** Same as TC-001; start with an empty cart.
- **Synthetic input:** `data/login-cases.csv`, row `TC-006`, credential key `validUser`.
- **Steps:** Select Name A–Z, Name Z–A, Price low–high, and Price high–low; check the visible product order after each selection.
- **Expected result:** Product names follow the selected alphabetic direction, and prices follow the selected numeric direction. Equal-priced products need not be ordered relative to one another.
- **Execution:** Passed; all four sort orders were verified in the automated run.
- **Automated test:** [`ShoppingTests.sortsProductsByNameAndPrice`](../src/test/java/com/qualityflow/android/ShoppingTests.java).

### TC-008 — Add and remove a product from the cart

- **Purpose:** Verify the inventory Add/Remove control and cart badge.
- **Category:** Cart / product selection.
- **Prerequisites:** Same as TC-001; cart must be empty.
- **Synthetic input:** `data/login-cases.csv`, row `TC-008`, credential key `validUser`.
- **Steps:** Add the Backpack, verify the cart count and Remove control, then remove it.
- **Expected result:** The cart count changes from zero to one and back to zero; the product control changes from Add to Remove and back.
- **Execution:** Passed; the cart badge and Add/Remove controls were verified in the automated run.
- **Automated test:** [`ShoppingTests.addsAndRemovesProductFromCart`](../src/test/java/com/qualityflow/android/ShoppingTests.java).

### TC-009 — Verify cart contents and shopping navigation

- **Purpose:** Verify selected products in the cart and retention when returning to Products.
- **Category:** Cart / navigation.
- **Prerequisites:** Same as TC-001; cart must be empty.
- **Synthetic input:** `data/login-cases.csv`, row `TC-009`, credential key `validUser`.
- **Steps:** Add the Backpack and Bike Light, open the cart, verify each product and its price/quantity, then continue shopping.
- **Expected result:** The cart contains exactly those two products at their expected prices and quantity one each; returning to Products preserves both selections.
- **Execution:** Passed; item titles, prices, quantities, and return navigation were verified. The case waits for cart rows and scrolls to the Continue Shopping control.
- **Automated test:** [`ShoppingTests.verifiesCartContentsAndShoppingNavigation`](../src/test/java/com/qualityflow/android/ShoppingTests.java).

### TC-010 — Require checkout information

- **Purpose:** Verify checkout blocks progression when required customer fields are missing.
- **Category:** Checkout / validation.
- **Prerequisites:** Same as TC-001; add one product before opening checkout.
- **Synthetic input:** `data/login-cases.csv`, row `TC-010`, credential key `validUser`; use synthetic first/last-name values.
- **Steps:** Continue with all fields blank, then fill first name only, then fill last name; attempt to continue after each step.
- **Expected result:** The form remains open and identifies the first missing required field each time; it does not advance to the overview until all required fields are populated.
- **Execution:** Passed; required-field messages for first name, last name, and postal code were verified.
- **Automated test:** [`ShoppingTests.requiresCheckoutInformationBeforeContinuing`](../src/test/java/com/qualityflow/android/ShoppingTests.java).

### TC-011 — Complete the demo checkout

- **Purpose:** Verify the order overview, arithmetic, and demo completion confirmation.
- **Category:** Checkout / happy path.
- **Prerequisites:** Same as TC-001; cart must be empty.
- **Synthetic input:** `data/login-cases.csv`, row `TC-011`, credential key `validUser`; use synthetic checkout details only.
- **Steps:** Add the Backpack, enter synthetic customer details, continue to the overview, verify the item and totals, finish, and return to Products.
- **Expected result:** The overview contains the selected item and expected price; total equals item total plus tax; the app displays an order-complete confirmation and clears the cart. This is the demo app's UI flow only, not a real purchase.
- **Execution:** Passed. The completion screen and Back Home navigation were verified, and the cart was cleared. The visible `THANK YOU FOR YOUR ORDER` message was confirmed in the emulator UI, but Appium does not expose that text through its accessibility tree/page source; the automated page check uses the Back Home control, so an exact text selector remains unverified. The Checkout Overview Cancel recovery locator was not exercised in a passing case.
- **Automated test:** [`ShoppingTests.completesDemoCheckoutWithExpectedSummary`](../src/test/java/com/qualityflow/android/ShoppingTests.java).

## Setup and execution

The original TC-001–TC-005 suite passed 5/5. The approved additions TC-006 and TC-008–TC-011 compiled successfully offline with cached Maven 3.9.11. TC-006, TC-008, TC-009, and TC-010 passed in one selected run; TC-011 passed in a focused retry after its completion-page check was corrected. All five approved additions therefore have successful executions across two invocations, not one all-green invocation. `QUALITYFLOW_CREDENTIALS_FILE` must be set only for the Maven process. Keep Maven and Appium output local; test and Appium logs must not be displayed or uploaded. This native Appium suite does not launch a browser and does not produce browser screenshots.
