package com.parabank.tests;

import com.aventstack.extentreports.Status;
import com.parabank.utilities.DriverManager;
import com.parabank.utilities.ExtentManager;
import com.parabank.utilities.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.lang.reflect.Method;

/**
 * Common setup/teardown shared by all test classes.
 *
 * <p>The browser is opened once per test class ({@code @BeforeClass}) and kept
 * alive across the ordered test methods. This is required because the ParaBank
 * flow is continuous: registering logs you in, then you log out, then you log
 * back in - all within the same browser session.</p>
 *
 * <ul>
 *   <li>{@code @BeforeSuite} - initialise the Extent report once.</li>
 *   <li>{@code @BeforeClass} - launch the browser.</li>
 *   <li>{@code @BeforeMethod} - create a report node for the test.</li>
 *   <li>{@code @AfterMethod} - log pass/fail/skip; screenshot on failure.</li>
 *   <li>{@code @AfterClass} - quit the browser.</li>
 *   <li>{@code @AfterSuite} - flush the report to disk.</li>
 * </ul>
 */
public abstract class BaseTest {

    protected WebDriver driver;
    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeSuite(alwaysRun = true)
    public void setupSuite() {
        ExtentManager.getInstance();
        log.info("===== TEST SUITE STARTED =====");
    }

    @BeforeClass(alwaysRun = true)
    public void launchBrowser() {
        driver = DriverManager.initDriver();
        log.info("Browser launched for class: {}", getClass().getSimpleName());
    }

    @BeforeMethod(alwaysRun = true)
    public void startTestNode(Method method) {
        log.info("----- Starting test: {} -----", method.getName());
        ExtentManager.createTest(method.getName(), method.getName());
    }

    @AfterMethod(alwaysRun = true)
    public void logResult(ITestResult result) {
        switch (result.getStatus()) {
            case ITestResult.FAILURE -> {
                log.error("Test FAILED: {}", result.getName(), result.getThrowable());
                ExtentManager.getTest().log(Status.FAIL, "Test failed: " + result.getThrowable());
                String path = ScreenshotUtils.capture(driver, result.getName() + "_FAILURE");
                if (path != null) {
                    ExtentManager.getTest().addScreenCaptureFromPath(path);
                }
            }
            case ITestResult.SUCCESS ->
                    ExtentManager.getTest().log(Status.PASS, "Test passed.");
            case ITestResult.SKIP ->
                    ExtentManager.getTest().log(Status.SKIP, "Test skipped: " + result.getThrowable());
            default -> { /* no-op */ }
        }
        log.info("----- Finished test: {} -----", result.getName());
    }

    @AfterClass(alwaysRun = true)
    public void quitBrowser() {
        DriverManager.quitDriver();
        log.info("Browser closed for class: {}", getClass().getSimpleName());
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        ExtentManager.flush();
        log.info("===== TEST SUITE FINISHED =====");
    }

    /** Helper: attach a success screenshot to the current report node. */
    protected void attachScreenshot(String label) {
        String path = ScreenshotUtils.capture(driver, label);
        if (path != null) {
            ExtentManager.getTest().addScreenCaptureFromPath(path);
        }
    }
}
