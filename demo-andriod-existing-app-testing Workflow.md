# demo-andriod-existing-app-testing

## Purpose and status

This project tests the installed Sauce Labs demo Android app using Java, TestNG, and Appium with synthetic demo data only. The original TC-001–TC-005 suite passed 5/5. The approved additions TC-006 and TC-008–TC-011 compiled successfully; TC-006, TC-008, TC-009, and TC-010 passed together, and TC-011 passed in a focused retry. The five approved additions have successful executions across two invocations.

![Android demo UI test flow](<./demo-andriod-existing-app-testing Workflow.svg>)

## Test flow

Ten native UI cases are defined; TC-007 was not selected:

- `TC-001`: valid demo user submits the login form and expects the Products screen.
- `TC-002`: invalid username submits the login form and expects the login error without access to Products.
- `TC-003`: invalid password submits the login form and expects the login error without access to Products.
- `TC-004`: valid demo user verifies the Sauce Labs Backpack name and price on Products.
- `TC-005`: valid demo user verifies Backpack details and returns to Products.
- `TC-006`: verify all four inventory sorting options.
- `TC-008`: verify add/remove controls and cart badge.
- `TC-009`: verify two cart items, quantities, prices, and return navigation.
- `TC-010`: verify required checkout-field validation.
- `TC-011`: verify demo checkout summary and completion.

The test setup returns to login through the app's Menu → Settings → Logout controls when the installed app is on Products. It recovers from product details, cart, and checkout screens through their UI navigation before logout. It clears only the visible login form fields. It does not clear app data, reset or reinstall the app, or restart the emulator or Appium.

The installed app was observed as package `com.swaglabsmobileapp` on `emulator-5554` (Android 13/API 33). Its APK is byte-identical to the supplied Sauce Labs sample APK 2.7.1, and `.SplashActivity` was confirmed as the launch activity. The tests target the installed package and do not use an APK-install capability.

## Components and files

- `pom.xml` and `testng.xml`: Maven, TestNG, Appium Java Client, JSON, Commons CSV, and suite configuration.
- `src/test/java/com/qualityflow/android/LoginTests.java`: TC-001–TC-005.
- `src/test/java/com/qualityflow/android/ShoppingTests.java`: TC-006 and TC-008–TC-011, all with successful executions.
- `src/test/java/com/qualityflow/android/AppiumTestBase.java`: Appium session setup against the installed package with `noReset=true`; no APK install capability.
- Page objects in `src/test/java/com/qualityflow/android/pages/`: login, product, cart, checkout-information, checkout-overview, and checkout-completion UI.
- `data/login-cases.csv`: ten case IDs, scenario names, and credential-key mappings only; no credential values.
- `src/test/java/com/qualityflow/android/data/`: CSV validation and credential JSON loading. `QUALITYFLOW_CREDENTIALS_FILE` points to the approved read-only source at runtime. Values are not printed or copied into this project.
- `tests/testcases.md`: prerequisites, synthetic data mapping, steps, expected outcomes, and automated-test references.
- `tests/test-report.md`: latest execution results, target/session notes, and remaining limitations.
- Read-only reference: `C:\Users\Hamayoon\eclipse-workspace\TDDFramework_1_Mobile_Automation_Original`. Its original login page prints usernames and passwords; that logging behavior is not used here.

The reference project's five annotated cases were mapped to TC-001–TC-005. TC-006 and TC-008–TC-011 were subsequently approved and implemented based on observed inventory sorting, cart controls, cart contents, and checkout validation. The full-checkout case completed through the demo confirmation screen and back navigation; Appium does not expose the visible confirmation sentence as text. There is no local API or mock service in this project. The user authorized the app-configured Sauce demo login destination, but static APK inspection did not identify its exact endpoint.

## Tools and setup

At Start, Java 24.0.2, ADB 37.0.0, Android SDK build-tools 36.0.0/36.1.0/37.0.0, Appium 3.5.0, and UiAutomator2 7.6.1 were available. The emulator was booted, the app package was installed, and Appium reported ready. Cached Maven 3.9.11 and the dependencies/plugins needed by this project were available locally; Maven is not on PATH.

The original five-case suite passed 5/5. The five new approved cases compiled offline with cached Maven 3.9.11 and each passed; TC-006/008/009/010 passed together, while TC-011 passed in a focused retry. The TC-011 completion page and Back Home navigation were reached, but Appium does not expose the visible `THANK YOU FOR YOUR ORDER` text to its accessibility tree/page source; the automated check uses the Back Home control and the text was visually confirmed in the emulator. The Checkout Overview Cancel recovery locator was not exercised in a passing case. The credential-source path must be set only in the Maven process; no credential values are copied into this project. The Appium server's HTTP-body redaction is unverified, so local test/Appium logs must be treated as sensitive. The user accepted possible synthetic-credential exposure in local logs and required that logs not be displayed or uploaded.

PowerShell credential-source setup (path only; do not enter credential values in chat):

```powershell
$env:QUALITYFLOW_CREDENTIALS_FILE = 'C:\Users\Hamayoon\eclipse-workspace\TDDFramework_1_Mobile_Automation_Original\src\test\resources\data\loginUsers.json'
```

## Limits and safety

The login flow was exercised only against the user-authorized Sauce demo app; no direct endpoint request or backend discovery was performed. The exact login backend endpoint remains unidentified. Test code does not log credential values, but Appium-side redaction is unverified; treat local logs as sensitive and do not display or upload them. Appium session discovery remains disabled; no unrelated session was closed or overridden.

The test runner created and quit its own Appium driver sessions. No explicit close/override action was sent for any pre-existing session. Appium session discovery remains unavailable, so the state of any unrelated existing session was not independently verified.
