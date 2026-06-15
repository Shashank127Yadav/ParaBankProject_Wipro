# ParaBank Selenium Automation Framework

A production-ready test automation framework that registers a brand-new user on
the [ParaBank](https://parabank.parasoft.com/parabank/register.htm) demo
application, logs out, and logs back in — built with the Page Object Model.

---

## Tech Stack

| Layer            | Tool                          |
|------------------|-------------------------------|
| Language         | Java 17+                      |
| Browser driver   | Selenium WebDriver 4.27       |
| Test runner      | TestNG 7.10                   |
| Build tool       | Maven                         |
| Driver binaries  | WebDriverManager 5.9          |
| Reporting        | Extent Reports 5 (Spark)      |
| Logging          | Log4j2                        |
| Design pattern   | Page Object Model (POM)       |

---

## Project Structure

```
parabank-automation/
├── pom.xml
├── testng.xml
├── README.md
├── logs/                                  # Log4j output (created at runtime)
├── test-output/
│   ├── ExtentReport.html                  # Generated after a run
│   └── screenshots/                       # PNG screenshots (created at runtime)
└── src/
    ├── main/
    │   ├── java/com/parabank/
    │   │   ├── pages/
    │   │   │   ├── BasePage.java           # Reusable element actions + waits
    │   │   │   ├── RegisterPage.java       # Registration page object
    │   │   │   ├── LoginPage.java          # Login (index) page object
    │   │   │   └── HomePage.java           # Logout + Accounts Overview
    │   │   └── utilities/
    │   │       ├── DriverManager.java      # Thread-safe WebDriver lifecycle
    │   │       ├── ConfigReader.java       # Reads config.properties
    │   │       ├── WaitUtils.java          # Explicit-wait wrappers
    │   │       ├── ScreenshotUtils.java    # Screenshot capture (file + Base64)
    │   │       ├── RandomDataGenerator.java # Unique username + random data
    │   │       └── ExtentManager.java      # Extent report manager
    │   └── resources/
    │       └── log4j2.xml                  # Logging configuration
    └── test/
        ├── java/com/parabank/tests/
        │   ├── BaseTest.java               # Setup/teardown + report hooks
        │   └── RegisterAndLoginTest.java   # TC1 Register / TC2 Logout / TC3 Login
        └── resources/
            └── config.properties           # URLs, browser, timeouts, paths
```

---

## Test Scenarios

| # | Test Case          | What it does                                                              |
|---|--------------------|---------------------------------------------------------------------------|
| 1 | User Registration  | Generates a unique username, fills all mandatory fields, submits, asserts the success message, screenshots. |
| 2 | Logout             | Clicks **Log Out**, asserts the *Customer Login* panel is back.           |
| 3 | Login              | Logs in with the credentials from TC1, asserts **Accounts Overview** is shown, screenshots. |

The three cases run **in order within one browser session**, because ParaBank
logs you in automatically after registration. The generated username/password
are stored in the test class and reused for login — no manual intervention.

---

## Prerequisites

- **JDK 17 or newer** — verify with `java -version`
- **Maven 3.8+** — verify with `mvn -version`
- **Google Chrome** installed (WebDriverManager downloads the matching driver)
- Internet access to `parabank.parasoft.com`

---

## How to Run

### Option A — Maven (recommended)

```bash
# from the project root (where pom.xml lives)
mvn clean test
```

This runs the suite defined in `testng.xml` via the Surefire plugin.

### Option B — Run testng.xml directly in the IDE

1. Import as an **existing Maven project** (Eclipse: *Import → Existing Maven Projects*; IntelliJ: *Open* → select `pom.xml`).
2. Let Maven download dependencies.
3. Right-click `testng.xml` → **Run As → TestNG Suite** (Eclipse) or **Run** (IntelliJ).

> Requires the TestNG plugin in your IDE.

### Run headless

Set `headless=true` in `src/test/resources/config.properties`.

---

## Configuration

All tunables live in `src/test/resources/config.properties`:

```properties
base.url=https://parabank.parasoft.com/parabank/register.htm
login.url=https://parabank.parasoft.com/parabank/index.htm
browser=chrome
headless=false
implicit.wait=10
explicit.wait=20
page.load.timeout=30
screenshot.path=test-output/screenshots/
extent.report.path=test-output/ExtentReport.html
```

---

## Outputs

After a run you will find:

| Artifact            | Location                                  |
|---------------------|-------------------------------------------|
| Extent HTML report  | `test-output/ExtentReport.html`           |
| Screenshots         | `test-output/screenshots/*.png`           |
| Logs                | `logs/automation.log`                     |
| TestNG default report | `test-output/index.html` (TestNG built-in) |

Open `test-output/ExtentReport.html` in a browser to see pass/fail status,
step logs, the generated username, and the embedded success screenshots.

**Expected screenshots:**
- `TC1_Registration_Success_<timestamp>.png` — registration confirmation
- `TC3_Login_Success_<timestamp>.png` — Accounts Overview page
- `*_FAILURE_<timestamp>.png` — captured automatically only if a test fails

---

## Framework Features

- **Page Object Model** — every page is its own class extending `BasePage`.
- **Explicit waits** — centralised in `WaitUtils`; no `Thread.sleep`.
- **Thread-safe driver** — `ThreadLocal<WebDriver>` ready for parallel runs.
- **Reusable actions** — `click`, `type`, `getText`, `isDisplayed` in `BasePage`.
- **Dynamic test data** — unique timestamp-based username each execution.
- **Screenshots on failure** — wired through the TestNG `@AfterMethod` hook.
- **Rich reporting** — Extent Reports with embedded screenshots.
- **Logging** — Log4j2 to console and `logs/automation.log`.
- **TestNG assertions** — used for every validation.
- **Externalised config** — URLs, browser, timeouts in one properties file.

---

## Notes

- Selenium 4.6+ ships **Selenium Manager**, which can resolve drivers on its
  own. WebDriverManager is included as well (per requirements) and is the
  explicit mechanism used in `DriverManager`.
- ParaBank is a shared public demo site; if a run ever fails on an assertion,
  open the failure screenshot in `test-output/screenshots/` to diagnose.
