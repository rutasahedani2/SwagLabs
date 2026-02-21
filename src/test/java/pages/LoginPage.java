package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import support.WaitUtils;

public class LoginPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    // Primary: data-test attributes (most stable, not tied to CSS/structure)
    private static final By USERNAME_INPUT  = By.id("user-name");
    private static final By PASSWORD_INPUT  = By.id("password");
    private static final By LOGIN_BUTTON    = By.id("login-button");
    private static final By ERROR_MESSAGE   = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public void enterUsername(String username) {
        type(USERNAME_INPUT, username);
    }

    public void enterPassword(String password) {
        type(PASSWORD_INPUT, password);
    }

    public void clickLogin() {
        click(LOGIN_BUTTON);
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    // ── Assertions / Getters ─────────────────────────────────────────────────

    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MESSAGE);
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    public boolean isOnLoginPage() {
        return WaitUtils.waitForUrlContains(driver, "saucedemo.com");
    }
}
