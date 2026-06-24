# OLX Selenium Tests

Automated UI tests for the OLX Pakistan website using Selenium WebDriver, TestNG and Maven.

## Summary

This repository contains a small test-suite that validates common user flows on https://www.olx.com.pk/. Tests are implemented in Java using Selenium WebDriver and TestNG and are executed via Maven. ChromeDriver is managed automatically with WebDriverManager.

## Tech stack

- Java 11
- Maven
- Selenium Java 4.x
- TestNG
- WebDriverManager (auto-downloads ChromeDriver)
- Apache Commons IO (for screenshots)

## Repository structure

- `src/main/java` — minimal application placeholder (`App.java`).
- `src/test/java` — TestNG test classes, primarily `com.olx.tests.OLXTests`.
- `screenshots/` — directory where test screenshots are saved on failure or by tests.
- `target/` — Maven build output (including surefire test reports).
- `pom.xml` — Maven configuration and dependencies.

## Requirements

- Java 11 (or later) installed and `JAVA_HOME` configured.
- Maven 3.6+ installed and on your `PATH`.
- Google Chrome installed (the tests use ChromeDriver).

Note: You do not need to manually download ChromeDriver. The project uses WebDriverManager which will automatically download and configure the appropriate driver.

## Setup

1. Clone the repository:

```bash
git clone <repository-url>
cd OLXSeleniumTests
```

2. (Optional) Verify Java and Maven:

```bash
java -version
mvn -v
```

## Running the tests

- Run the full test suite with Maven:

```bash
mvn test
```

- Run a single test class (example):

```bash
mvn -Dtest=com.olx.tests.OLXTests test
```

- Run a single TestNG method (example):

```bash
mvn -Dtest=com.olx.tests.OLXTests#testHomepageLoads test
```

When the tests run, Chrome will be launched with the options configured in the test setup (maximized window, notifications disabled). Screenshots are saved to the `screenshots/` directory with the test name.

## Test details

The test class `com.olx.tests.OLXTests` contains UI checks and flows including:

- Homepage load and title check
- Search functionality (example: "Honda Civic")
- Header/logo visibility
- Category navigation (Mobiles, Cars, Motors, Properties)
- Sell flow (presence and clickability of Sell button)
- Login popup presence
- Empty search behavior

Each test takes a screenshot at the end and uses sensible waits and fallback locators to be resilient to minor site changes.

## Reports and artifacts

- Maven Surefire/TestNG reports are written to `target/surefire-reports/`.
- Open `target/surefire-reports/index.html` or `target/surefire-reports/emailable-report.html` to view HTML reports.
- Screenshots saved by tests are placed in the `screenshots/` folder.

## Troubleshooting

- If a test fails due to driver or browser mismatch, ensure your Chrome is up to date. WebDriverManager attempts to fetch a compatible driver automatically.
- If tests fail due to timing or dynamic content, consider increasing timeouts in `OLXTests.setUp()` (`WebDriverWait` durations) or adding targeted waits.
- To run in a CI environment or headless, modify `ChromeOptions` in `OLXTests.setUp()` to include `--headless=new` (or `--headless` for older Chrome) and disable any GUI-dependent calls.

## Contributing

- Open an issue or submit a PR for bug fixes or new tests.
- Follow the existing style: TestNG tests in `src/test/java`, helper methods inside the test classes or extracted utility classes.

## License

This repository does not include a license file. Add a `LICENSE` if you wish to make the code explicitly open source.

---

If you want, I can also:

- Add a `maven-surefire-plugin` configuration to customize TestNG execution.
- Add a small script to run tests headless in CI.
- Add a PR-ready `README` badge and sample CI config (GitHub Actions) to run the tests.
