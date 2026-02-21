package support;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * WaitUtils - Centralised explicit wait strategies.
 *
 * Philosophy: ZERO Thread.sleep() calls. All waits use WebDriverWait with
 * ExpectedConditions, making tests resilient to minor timing variations.
 */
public class WaitUtils {

    private static final Logger log = LoggerFactory.getLogger(WaitUtils.class);
    private static final int DEFAULT_TIMEOUT_SECONDS = 15;
    private static final int POLLING_INTERVAL_MS = 300;

    private WaitUtils() {}

    private static WebDriverWait getWait(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds),
                Duration.ofMillis(POLLING_INTERVAL_MS));
    }

    /**
     * Wait until element is visible in the DOM and on screen.
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return waitForVisibility(driver, locator, DEFAULT_TIMEOUT_SECONDS);
    }

    public static WebElement waitForVisibility(WebDriver driver, By locator, int timeoutSeconds) {
        log.debug("Waiting for visibility of: {}", locator);
        return getWait(driver, timeoutSeconds)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Wait until element is clickable (visible + enabled).
     */
    public static WebElement waitForClickability(WebDriver driver, By locator) {
        return waitForClickability(driver, locator, DEFAULT_TIMEOUT_SECONDS);
    }

    public static WebElement waitForClickability(WebDriver driver, By locator, int timeoutSeconds) {
        log.debug("Waiting for clickability of: {}", locator);
        return getWait(driver, timeoutSeconds)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Wait until an element is no longer visible (e.g. loading spinner disappears).
     */
    public static boolean waitForInvisibility(WebDriver driver, By locator) {
        log.debug("Waiting for invisibility of: {}", locator);
        return getWait(driver, DEFAULT_TIMEOUT_SECONDS)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Wait until a URL contains the given fragment.
     */
    public static boolean waitForUrlContains(WebDriver driver, String urlFragment) {
        log.debug("Waiting for URL to contain: {}", urlFragment);
        return getWait(driver, DEFAULT_TIMEOUT_SECONDS)
                .until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Wait until the text of an element equals the expected value.
     */
    public static boolean waitForTextToBe(WebDriver driver, By locator, String expectedText) {
        log.debug("Waiting for text '{}' in element: {}", expectedText, locator);
        return getWait(driver, DEFAULT_TIMEOUT_SECONDS)
                .until(ExpectedConditions.textToBe(locator, expectedText));
    }

    /**
     * Retry-based wait: polls a condition until true or timeout.
     * Useful for eventual consistency in DB validation checks.
     */
    public static boolean retryUntilTrue(java.util.function.Supplier<Boolean> condition,
                                          int maxRetries, int intervalMs) {
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                if (condition.get()) {
                    log.debug("Condition met on attempt {}", attempt);
                    return true;
                }
            } catch (Exception e) {
                log.warn("Attempt {} threw exception: {}", attempt, e.getMessage());
            }
            try {
                Thread.sleep(intervalMs); // only acceptable sleep: retry polling
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
        log.error("Condition not met after {} retries", maxRetries);
        return false;
    }
}
