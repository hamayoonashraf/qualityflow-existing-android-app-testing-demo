# Test Execution Report — demo-andriod-existing-app-testing

## Result

**Latest combined run: PASS** — 10 tests run, 10 passed, 0 failures, 0 errors, 0 skipped.

This is the first run in which all 10 approved cases passed together in one Maven invocation. Earlier, TC-011 passed only in a separate focused retry.

| Case | Result | Verified outcome |
|---|---|---|
| TC-001 — Valid demo login opens Products | Passed | Products screen was reached. |
| TC-002 — Invalid username is rejected | Passed | Expected login error appeared; Products did not open. |
| TC-003 — Invalid password is rejected | Passed | Expected login error appeared; Products did not open. |
| TC-004 — Backpack details are correct on Products | Passed | Backpack name and `$29.99` price were verified. |
| TC-005 — Backpack details page content and return navigation | Passed | Backpack name and description were verified; return navigation reached Products. |
| TC-006 — Sort the product inventory | Passed | All four requested name/price orderings were verified. |
| TC-008 — Add and remove a product from the cart | Passed | Cart badge and product Add/Remove state changed as expected. |
| TC-009 — Verify cart contents and shopping navigation | Passed | Two item titles, prices, quantities, and return navigation were verified. |
| TC-010 — Require checkout information | Passed | First name, last name, and postal-code validation messages were verified. |
| TC-011 — Complete the demo checkout | Passed | Overview summary and completion navigation were verified; the cart was cleared. |

## Previous five-case result

**Original suite: PASS** — 5 tests run, 0 failures, 0 errors, 0 skipped.

| Case | Result | Verified outcome |
|---|---|---|
| TC-001 — Valid demo login opens Products | Passed | Products screen was reached. |
| TC-002 — Invalid username is rejected | Passed | Expected login error appeared; Products did not open. |
| TC-003 — Invalid password is rejected | Passed | Expected login error appeared; Products did not open. |
| TC-004 — Backpack details are correct on Products | Passed | Backpack name and `$29.99` price were verified. |
| TC-005 — Backpack details page content and return navigation | Passed | Backpack name and description were verified; return navigation reached Products. |

## Approved shopping cases

**Compilation:** Passed offline with cached Maven 3.9.11.

| Case | Result | Verified outcome |
|---|---|---|
| TC-006 — Sort the product inventory | Passed | All four requested name/price orderings were verified. |
| TC-008 — Add and remove a product from the cart | Passed | Cart badge and product Add/Remove state changed as expected. |
| TC-009 — Verify cart contents and shopping navigation | Passed | Two item titles, prices, quantities, and return navigation were verified. The cart page scrolls to the Continue Shopping control. |
| TC-010 — Require checkout information | Passed | First name, last name, and postal-code validation messages were verified. |
| TC-011 — Complete the demo checkout | Passed in a focused retry | Summary arithmetic and navigation to the completion screen/Back Home control were verified; returning to Products cleared the cart. The visible `THANK YOU FOR YOUR ORDER` message was confirmed visually, but its text is not exposed through Appium's accessibility tree/page source. The automation uses the Back Home control as the completion-page marker; an exact message-text selector remains unverified. The Checkout Overview Cancel recovery locator was not exercised in a passing case. |

The four cases TC-006 and TC-008–TC-010 passed together. TC-011 passed in a separate focused retry after correcting the completion-page marker. A later single invocation passed all 10 approved cases together.

## Reference-project comparison

The read-only reference contains five annotated UI tests. TC-001 and TC-002 already covered its successful-login and invalid-username cases. This project added TC-003 (invalid password), TC-004 (Backpack listing), and TC-005 (Backpack details and return navigation). All five reference cases were applicable and migrated; none were omitted.

## Environment and scope

- Date: 2026-12-22
- App: `com.swaglabsmobileapp`, version 2.7.1, on `emulator-5554` (Android 13/API 33)
- Installed APK: byte-identical to the supplied Sauce Labs demo APK
- Runner: cached Maven 3.9.11, offline mode; Java, TestNG, and Appium
- Data: approved external synthetic credential source; values are intentionally omitted
- Scope: native UI only; no APK install, app-data reset, emulator restart, or Appium restart
- Session inventory: Appium discovery remains disabled; no unrelated session was closed or overridden

## Session handling

The suite created and quit its own Appium driver session for each test. No explicit close or override was sent for any unrelated session. Appium session discovery remains unavailable, so session state was not independently queried.

## Logging and target notes

The user authorized the app-configured Sauce demo login destination and accepted possible synthetic-credential exposure in local logs. Appium request-body redaction remains unverified. Maven output was redirected to a private temporary file and deleted; raw test and Appium logs were not displayed or uploaded. The credential-source path was set only in the Maven process, and no credential values were copied into the project or report.

The APK is the official Sauce Labs sample app artifact, but static inspection did not identify its exact login backend endpoint. No direct backend request or discovery was performed.

## Limitations

This report verifies the original five reference UI behaviors and the five approved shopping UI behaviors. It does not claim API/backend coverage or independently verify Appium session inventory or log redaction.

## Follow-up scope

TC-006 and TC-008–TC-011 were approved, implemented, compiled, and run as documented above. TC-007 was not selected. No emulator restart or app-data reset occurred.
