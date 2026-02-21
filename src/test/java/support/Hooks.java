package support;

import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import config.ConfigManager;

/**
 * Cucumber Hooks - lifecycle management for each scenario.
 */
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);

    @Before(order = 0)
    public void setUp(Scenario scenario) {
        log.info("========================================");
        log.info("Starting Scenario: {}", scenario.getName());
        log.info("Tags: {}", scenario.getSourceTagNames());
        log.info("========================================");
        DriverFactory.initDriver();
        WebDriver driver = DriverFactory.getDriver();
        driver.get(ConfigManager.get("BASE_URL", "https://www.saucedemo.com"));
        log.info("Navigated to: {}", driver.getCurrentUrl());
    }

    @After(order = 0)
    public void tearDown(Scenario scenario) {
        log.info("Scenario '{}' finished with status: {}", scenario.getName(), scenario.getStatus());

        if (scenario.isFailed()) {
            captureScreenshot(scenario);
        }

        DriverFactory.quitDriver();
        log.info("========================================\n");
    }

    @AfterAll
    public static void afterAll() {
        ExtentReportManager.flushReport();
    }

    private void captureScreenshot(Scenario scenario) {
        try {
            WebDriver driver = DriverFactory.getDriver();
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", "Screenshot on Failure - " + scenario.getName());
            log.info("Screenshot captured for failed scenario: {}", scenario.getName());
        } catch (Exception e) {
            log.error("Failed to capture screenshot: {}", e.getMessage());
        }
    }
}
