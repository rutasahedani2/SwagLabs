package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import support.WaitUtils;

/**
 * CheckoutPage - Covers both Checkout Step One (info) and Step Two (overview).
 */
public class CheckoutPage extends BasePage {

    // ── Step One Locators ─────────────────────────────────────────────────────
    private static final By FIRST_NAME_INPUT  = By.cssSelector("[data-test='firstName']");
    private static final By LAST_NAME_INPUT   = By.cssSelector("[data-test='lastName']");
    private static final By POSTAL_CODE_INPUT = By.cssSelector("[data-test='postalCode']");
    private static final By CONTINUE_BUTTON   = By.cssSelector("[data-test='continue']");
    private static final By CANCEL_BUTTON     = By.cssSelector("[data-test='cancel']");
    private static final By ERROR_MESSAGE     = By.cssSelector("[data-test='error']");

    // ── Step Two Locators ─────────────────────────────────────────────────────
    private static final By FINISH_BUTTON     = By.cssSelector("[data-test='finish']");
    private static final By SUMMARY_TOTAL     = By.cssSelector("[data-test='total-label']");

    // ── Confirmation Locators ─────────────────────────────────────────────────
    private static final By CONFIRMATION_HEADER  = By.cssSelector("[data-test='complete-header']");
    private static final By CONFIRMATION_TEXT    = By.cssSelector("[data-test='complete-text']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    // ── Step One Actions ──────────────────────────────────────────────────────

    public void fillShippingInfo(String firstName, String lastName, String postalCode) {
        WaitUtils.waitForUrlContains(driver, "checkout-step-one.html");
        type(FIRST_NAME_INPUT, firstName);
        type(LAST_NAME_INPUT, lastName);
        type(POSTAL_CODE_INPUT, postalCode);
    }

    public void clickContinue() {
        click(CONTINUE_BUTTON);
        WaitUtils.waitForUrlContains(driver, "checkout-step-two.html");
    }

    // ── Step Two Actions ──────────────────────────────────────────────────────

    public void clickFinish() {
        click(FINISH_BUTTON);
        WaitUtils.waitForUrlContains(driver, "checkout-complete.html");
    }

    // ── Assertions / Getters ─────────────────────────────────────────────────

    public boolean isOnCheckoutComplete() {
        return WaitUtils.waitForUrlContains(driver, "checkout-complete.html");
    }

    public String getConfirmationHeader() {
        return getText(CONFIRMATION_HEADER);
    }

    public String getConfirmationText() {
        return getText(CONFIRMATION_TEXT);
    }

    public String getOrderTotal() {
        return getText(SUMMARY_TOTAL);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MESSAGE);
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }
}
