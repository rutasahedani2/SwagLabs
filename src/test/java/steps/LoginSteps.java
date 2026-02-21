package steps;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;
import pages.LoginPage;
import pages.ProductsPage;
import support.DriverFactory;
import support.TestDataLoader;

/**
 * LoginSteps - Step definitions for login scenarios.
 *
 * Rules:
 * - NO locators here (all in page objects)
 * - Delegates all browser interactions to page objects
 * - Only assertion logic lives here
 */
public class LoginSteps {

    private final LoginPage loginPage;
    private final ProductsPage productsPage;

    public LoginSteps() {
        this.loginPage    = new LoginPage(DriverFactory.getDriver());
        this.productsPage = new ProductsPage(DriverFactory.getDriver());
    }

    @Given("I am on the SauceDemo login page")
    public void iAmOnSauceDemo() {
        // Navigation handled by Hooks.setUp() - just validate we're there
        Assertions.assertTrue(loginPage.getCurrentUrl().contains("saucedemo.com"),
                "Should be on SauceDemo login page");
    }

    @Given("I login as a {string}")
    public void iLoginAs(String userKey) {
        JsonNode user = TestDataLoader.getUser(userKey);
        String username = user.path("username").asText();
        String password = user.path("password").asText();
        loginPage.login(username, password);
    }

    @When("I attempt login with username {string} and password {string}")
    public void iAttemptLogin(String username, String password) {
        loginPage.login(username, password);
    }

    @Then("I should be on the products page")
    public void iShouldBeOnProductsPage() {
        Assertions.assertTrue(productsPage.isOnProductsPage(),
                "Expected to be on Products page after successful login");
        Assertions.assertEquals("Products", productsPage.getPageTitle(),
                "Products page title should be 'Products'");
    }

    @Then("I should see the error message {string}")
    public void iShouldSeeErrorMessage(String expectedMessage) {
        Assertions.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be visible");
        Assertions.assertEquals(expectedMessage, loginPage.getErrorMessage(),
                "Error message text mismatch");
    }

    @Then("I should remain on the login page")
    public void iShouldRemainOnLoginPage() {
        Assertions.assertFalse(loginPage.getCurrentUrl().contains("inventory.html"),
                "User should NOT be redirected to inventory after failed login");
        Assertions.assertTrue(loginPage.getCurrentUrl().contains("saucedemo.com"),
                "User should remain on the SauceDemo login page");
    }
}
