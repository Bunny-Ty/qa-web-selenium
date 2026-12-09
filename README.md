# qa-web-selenium

![CI](https://github.com/Bunny-Ty/qa-web-selenium/actions/workflows/ci.yml/badge.svg)

End-to-end UI test automation for the demo shop [Automation Exercise](https://automationexercise.com), built with Selenium WebDriver, Java, TestNG and Allure. Tests run in GitHub Actions on every push to `main`, and the Allure report is published to GitHub Pages.

**Live report:** https://bunny-ty.github.io/qa-web-selenium/

## Application Under Test

- App: [Automation Exercise](https://automationexercise.com), a public demo e-commerce site made for practicing test automation. It is shared and not under my control, so its data and speed can change at any time.
- Automated so far: smoke check, registration, login, product catalog (list, categories, brands), product details and reviews, the shopping cart, product search, checkout, contact us and newsletter subscription.

## Tech Stack

- Java 23 and Maven
- Selenium WebDriver 4.27.0 with Chrome
- TestNG 7.10.2 (`@DataProvider` for data-driven tests)
- Allure 2.29.0 for reporting
- GitHub Actions (CI) and GitHub Pages (report)

## Project Structure

- `docs/test-plan/`: test plan, risks and initial findings
- `docs/test-cases/`: manual test cases by feature
- `docs/bug-reports/`: bug reports
- `src/main/java/core/`: driver factory, configuration, test data, advertising popup handling
- `src/main/java/pages/`: page objects (Page Object Model)
- `src/test/java/tests/`: TestNG tests
- `.github/workflows/ci.yml`: CI workflow

## How to Run

Requirements: JDK 23, Maven 3.9 and Google Chrome.

```
mvn clean test                          # Chrome window visible
mvn clean test -Dheadless=true          # headless, as in CI
mvn clean test -Dheadless=true -Dtest=CartTest#severalProductsShowRightTotals
```

Open the Allure results on your machine with `npx --yes allure-commandline serve allure-results`.

No secrets are needed. Every test that needs an account creates one at run time with a unique `@example.com` email and a generated password, then deletes it.

## Continuous Integration

The `CI` workflow runs on pushes to `main`, on pull requests and on demand. The `test` job runs `mvn clean test -Dheadless=true` on Ubuntu. The `report` job (only on `main`) builds the Allure report and publishes it to GitHub Pages, even when tests fail. When a test fails, the Surefire reports are uploaded as an artifact.

## Results

- 130 automated tests: Smoke 1, Registration 19, Login 8, Catalog 20, Product details 8, Cart 18, Search 9, Checkout 12, Contact us 7, Subscription 12, Navigation 16.
- 110 documented test cases: 77 marked Auto = Yes, 25 manual, 8 defect candidates that stay manual until the behavior is confirmed. A data-driven case can become several tests.
- A full run takes about 6 to 11 minutes in CI, depending on the speed of the site.
- Allure report: https://bunny-ty.github.io/qa-web-selenium/ (updated after every run on `main`).
- Seven defect candidates found while exploring the site are listed in the test plan (section 10). Three of them (FND-01 to FND-03) are confirmed as five bug reports in `docs/bug-reports/`; the other four are not confirmed yet.

## How the Tests Deal with a Shared Public Site

- Test data is read at run time and checked by relationships (for example, line total equals price times quantity). Fixed data lives in one class with the date it was observed.
- Waits are conditional; there are no fixed sleeps.
- The advertising popup that sometimes blocks clicks is closed by a helper, and clicks covered by an ad are retried with a report of the element that blocked them.
- The site sometimes answers with a heavy load page or loads very slowly. Page loads are limited to 60 seconds and retried, and a failed test is retried once (the first failure is printed as a `RETRY` line in the log). A test that fails twice is reported as failed.
- Failure messages include the URL, the page title and the state of the site to make intermittent failures easier to investigate.

## Commit Convention

Every commit starts with the Jira ticket key and an English description: `PROJECT-xx: message`.
