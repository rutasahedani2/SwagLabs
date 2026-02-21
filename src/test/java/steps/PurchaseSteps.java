package steps;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;
import pages.CartPage;
import pages.CheckoutPage;
import pages.ProductsPage;
import support.DriverFactory;
import support.TestDataLoader;

/**
 * PurchaseSteps - Step definitions for the end-to-end purchase flow.
 *
 * Rules:
 * - NO locators here (all in page objects)
 * - Delegates all browser interactions to page objects
 */
public class PurchaseSteps {

    private final ProductsPage productsPage;
    private final CartPage     cartPage;
    private final CheckoutPage checkoutPage;

    public PurchaseSteps() {
        this.productsPage = new ProductsPage(DriverFactory.getDriver());
        this.cartPage     = new CartPage(DriverFactory.getDriver());
        this.checkoutPage = new CheckoutPage(DriverFactory.getDriver());
    }

    @When("I add {string} to the cart")
    public void iAddProductToCart(String productName) {
        productsPage.addProductToCart(productName);
    }

    @Then("the cart badge should show {string}")
    public void cartBadgeShouldShow(String expectedCount) {
        Assertions.assertTrue(productsPage.isCartBadgeVisible(),
                "Cart badge should be visible after adding item");
        Assertions.assertEquals(expectedCount, productsPage.getCartBadgeCount(),
                "Cart badge count mismatch");
    }

    @When("I navigate to the cart")
    public void iNavigateToCart() {
        productsPage.goToCart();
        Assertions.assertTrue(cartPage.isOnCartPage(), "Should be on the cart page");
    }

    @When("I proceed to checkout")
    public void iProceedToCheckout() {
        cartPage.proceedToCheckout();
    }

    @When("I fill checkout details with {string} customer data")
    public void iFillCheckoutDetails(String checkoutKey) {
        JsonNode data = TestDataLoader.getCheckoutData(checkoutKey);
        checkoutPage.fillShippingInfo(
                data.path("firstName").asText(),
                data.path("lastName").asText(),
                data.path("postalCode").asText()
        );
        checkoutPage.clickContinue();
    }

    @When("I complete the order")
    public void iCompleteTheOrder() {
        checkoutPage.clickFinish();
    }

    @Then("I should see the order confirmation page")
    public void iShouldSeeOrderConfirmationPage() {
        Assertions.assertTrue(checkoutPage.isOnCheckoutComplete(),
                "Should be on checkout-complete page");
    }

    @Then("the confirmation message should be {string}")
    public void confirmationMessageShouldBe(String expectedMessage) {
        Assertions.assertEquals(expectedMessage, checkoutPage.getConfirmationHeader(),
                "Order confirmation header mismatch");
    }
}
