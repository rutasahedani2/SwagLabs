package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import support.WaitUtils;

import java.util.List;

public class ProductsPage extends BasePage {

    //  Locators 
    private static final By PAGE_TITLE       = By.cssSelector("[data-test='title']");
    private static final By CART_BADGE       = By.cssSelector("[data-test='shopping-cart-badge']");
    private static final By CART_LINK        = By.cssSelector("[data-test='shopping-cart-link']");
    private static final By INVENTORY_ITEMS  = By.cssSelector("[data-test='inventory-item']");
    private static final By ITEM_NAME        = By.cssSelector("[data-test='inventory-item-name']");

    private static final String ADD_TO_CART_TEMPLATE = "[data-test='add-to-cart-%s']";

    // Fallback add to cart button locator
    private static final String ADD_TO_CART_FALLBACK_XPATH =
            "//div[@class='inventory_item'][.//div[@class='inventory_item_name' and text()='%s']]//button[contains(@class,'btn_inventory')]";

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    //  Actions 
// Add product to cart
   
    public void addProductToCart(String productName) {
        String slug = productName.toLowerCase().replace(" ", "-");
        By addToCartLocator = By.cssSelector(String.format(ADD_TO_CART_TEMPLATE, slug));
        click(addToCartLocator);
    }

   
    public void addProductToCartFallback(String productName) {
        By fallback = By.xpath(String.format(ADD_TO_CART_FALLBACK_XPATH, productName));
        click(fallback);
    }

// Verification
    public boolean isOnProductsPage() {
        return WaitUtils.waitForUrlContains(driver, "inventory.html");
    }

    public String getPageTitle() {
        return getText(PAGE_TITLE);
    }

    public String getCartBadgeCount() {
        return getText(CART_BADGE);
    }

    public boolean isCartBadgeVisible() {
        return isDisplayed(CART_BADGE);
    }

    public void goToCart() {
        click(CART_LINK);
    }

    public List<WebElement> getAllProductItems() {
        return driver.findElements(INVENTORY_ITEMS);
    }
}
