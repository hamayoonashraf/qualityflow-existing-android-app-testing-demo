# QualityFlow: Android existing-app testing demo

A QA demo on an **existing public Android sample shopping app**. It uses Java, TestNG and Appium (UiAutomator2) to test login, product listing, cart and checkout on an emulator. Built with the QualityFlow QA agent. All data is synthetic demo data.

![Android demo UI test flow](<./demo-andriod-existing-app-testing Workflow.svg>)

## What is tested

Ten native UI cases (TC-007 was not selected):

| Case | Checks |
|---|---|
| TC-001 | Valid demo login opens the Products screen |
| TC-002 | Invalid username is rejected |
| TC-003 | Invalid password is rejected |
| TC-004 | Backpack name and price on Products |
| TC-005 | Backpack details page and return navigation |
| TC-006 | All four product sort orders |
| TC-008 | Add and remove a product, cart badge |
| TC-009 | Cart contents, quantities, prices and navigation |
| TC-010 | Required checkout fields show validation messages |
| TC-011 | Demo checkout summary and completion |

Full steps and expected results: [`tests/testcases.md`](tests/testcases.md). Latest run results and limitations: [`tests/test-report.md`](tests/test-report.md).

## Latest result

The last full local run (Android 13 / API 33 emulator, Appium) passed **10 of 10** cases. Details are in [`tests/test-report.md`](tests/test-report.md).

## Tech stack

- Java, TestNG, Maven
- Appium Java Client 10.1.1 with the UiAutomator2 driver
- Page-object pattern (`src/test/java/com/qualityflow/android/pages/`)
- Data-driven login cases from `data/login-cases.csv` (case IDs and credential keys only, no credential values)
- GitHub Actions workflows in `.github/workflows/`

## Project layout

- `src/test/java/com/qualityflow/android/LoginTests.java`: TC-001 to TC-005
- `src/test/java/com/qualityflow/android/ShoppingTests.java`: TC-006 and TC-008 to TC-011
- `src/test/java/com/qualityflow/android/AppiumTestBase.java`: Appium session setup against the installed app (`noReset=true`, no APK install)
- `testng.xml`: suite and device settings
- `data/login-cases.csv`: case-to-credential-key mapping
- `tests/`: test cases and test report

## Run locally

Prerequisites:

1. JDK 17 and Maven.
2. Node.js with Appium and the UiAutomator2 driver (`appium driver install uiautomator2`).
3. An Android emulator (API 33 was used) with the public sample app already installed. The tests target the installed package and do not install an APK.
4. A local JSON file with the demo credentials, outside the repository. Set the environment variable `QUALITYFLOW_CREDENTIALS_FILE` to its path. Credential values are never stored in this repo, printed or logged by the tests.

Then start Appium and run:

```
appium
mvn test
```

## Continuous integration

- **Android Maven compile** (`android-ci.yml`): compiles the project on every push.
- **Android Appium tests** (`android-appium.yml`): experimental. It starts an API 33 emulator and Appium in GitHub Actions. A fresh CI emulator does not have the sample app installed and has no credentials file, so this workflow needs those two steps before the Appium tests can pass there.

## Data and safety

- Only synthetic demo data is used. No real accounts, customers or personal data.
- The tests never reset app data, reinstall the app or restart the emulator.
- Credentials are read at run time from a local file and are not committed.

## Limitations

- Native UI only; no API or backend coverage.
- The "THANK YOU FOR YOUR ORDER" text is not exposed to Appium, so TC-011 uses the Back Home control as the completion marker.
- Appium session inventory and request-log redaction are not independently verified.
