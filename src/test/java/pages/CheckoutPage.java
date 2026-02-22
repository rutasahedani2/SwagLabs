package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import support.WaitUtils;

// full flow of checkout

public class CheckoutPage extends BasePage {

    // Locators on 1st page
    private static final By FIRST_NAME_INPUT  = By.cssSelector("[data-test='firstName']");
    private static final By LAST_NAME_INPUT   = By.cssSelector("[data-test='lastName']");
    private static final By POSTAL_CODE_INPUT = By.cssSelector("[data-test='postalCode']");
    private static final By CONTINUE_BUTTON   = By.cssSelector("[data-test='continue']");
    private static final By CANCEL_BUTTON     = By.cssSelector("[data-test='cancel']");
    private static final By ERROR_MESSAGE     = By.cssSelector("[data-test='error']");

    // Locators on 2nd page
    private static final By FINISH_BUTTON     = By.cssSelector("[data-test='finish']");
    private static final By SUMMARY_TOTAL     = By.cssSelector("[data-test='total-label']");

    // Confirmation Locators 
    private static final By CONFIRMATION_HEADER  = By.cssSelector("[data-test='complete-header']");
    private static final By CONFIRMATION_TEXT    = By.cssSelector("[data-test='complete-text']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    // Actions on 1st page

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

    // Actions on 2nd page

    public void clickFinish() {
        click(FINISH_BUTTON);
        WaitUtils.waitForUrlContains(driver, "checkout-complete.html");
    }

    // Verification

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
