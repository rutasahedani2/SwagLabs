package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import support.WaitUtils;

/**
 * CartPage - Encapsulates locators and actions for the shopping cart page.
 */
public class CartPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    private static final By CART_ITEM_NAMES    = By.cssSelector("[data-test='inventory-item-name']");
    private static final By CHECKOUT_BUTTON    = By.cssSelector("[data-test='checkout']");
    private static final By CONTINUE_SHOPPING  = By.cssSelector("[data-test='continue-shopping']");
    private static final By CART_TITLE         = By.cssSelector("[data-test='title']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public void proceedToCheckout() {
        click(CHECKOUT_BUTTON);
        WaitUtils.waitForUrlContains(driver, "checkout-step-one.html");
    }

    public void continueShopping() {
        click(CONTINUE_SHOPPING);
    }

    // ── Assertions / Getters ─────────────────────────────────────────────────

    public boolean isOnCartPage() {
        return WaitUtils.waitForUrlContains(driver, "cart.html");
    }

    public boolean isItemInCart(String productName) {
        return driver.findElements(CART_ITEM_NAMES)
                .stream()
                .anyMatch(el -> el.getText().equalsIgnoreCase(productName));
    }
}
