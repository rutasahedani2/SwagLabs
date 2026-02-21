# SauceDemo BDD Automation Framework

**Tech Stack:** Java 11 · Selenium 4 · Cucumber 7 · JUnit 5 · Maven  
**Target:** [https://www.saucedemo.com](https://www.saucedemo.com)

---

## Table of Contents
1. [Setup Instructions](#setup-instructions)
2. [How to Run Tests](#how-to-run-tests)
3. [How to Change Browser / Headless Mode](#how-to-change-browser--headless-mode)
4. [Locator Strategy](#locator-strategy-for-adding-sauce-labs-backpack)
5. [Database Testing Design](#database-testing-with-automation)
6. [Engineering Notes](#engineering-notes)

---

## Setup Instructions

### Prerequisites
- Java 11+
- Maven 3.8+
- Chrome / Firefox / Edge (WebDriverManager auto-downloads the driver)

### Install dependencies

```bash
git clone https://github.com/your-username/saucedemo-automation.git
cd saucedemo-automation
mvn dependency:resolve
```

### Configure environment (optional)
Copy `.env.example` to `.env` and fill in any overrides:
```bash
cp config/.env.example .env
```
The framework reads config in this priority order:
1. `-D` system properties (Maven command line)
2. Environment variables (`.env` / CI secrets)
3. `src/test/resources/config/config.properties`
4. Hardcoded defaults

---

## How to Run Tests

### Run all tests
```bash
mvn test
```

### Run only @smoke tests
```bash
mvn test -Dcucumber.filter.tags="@smoke"
```

### Run only @negative tests
```bash
mvn test -Dcucumber.filter.tags="@negative"
```

### Run only the happy path
```bash
mvn test -Dcucumber.filter.tags="@happy-path"
```

### Run with HTML + Extent reports
Reports auto-generate to:
- `target/cucumber-reports/cucumber.html`
- `target/reports/ExtentReport_<timestamp>.html`

---

## How to Change Browser / Headless Mode

### Via Maven command line
```bash
# Firefox headless
mvn test -DBROWSER=firefox -DHEADLESS=true

# Chrome visible (default)
mvn test -DBROWSER=chrome -DHEADLESS=false

# Edge headless
mvn test -DBROWSER=edge -DHEADLESS=true
```

### Via config.properties
Edit `src/test/resources/config/config.properties`:
```properties
BROWSER=chrome
HEADLESS=false
```

### Via environment variable
```bash
export BROWSER=firefox
export HEADLESS=true
mvn test
```

---

## Locator Strategy for Adding "Sauce Labs Backpack"

### Primary Strategy — `data-test` Attribute (Preferred)

```java
By.cssSelector("[data-test='add-to-cart-sauce-labs-backpack']")
```

**How it works:**  
The product name `"Sauce Labs Backpack"` is normalized to a slug: `sauce-labs-backpack`. This slug is combined into the standard SauceDemo `data-test` pattern for add-to-cart buttons.

**In code (ProductsPage.java):**
```java
private static final String ADD_TO_CART_TEMPLATE = "[data-test='add-to-cart-%s']";

public void addProductToCart(String productName) {
    String slug = productName.toLowerCase().replace(" ", "-");
    By addToCartLocator = By.cssSelector(String.format(ADD_TO_CART_TEMPLATE, slug));
    click(addToCartLocator);
}
```

**Why it's robust:**
- `data-test` attributes are explicitly added for test automation — they survive CSS refactors, layout changes, and style updates
- Not tied to DOM position, class names, or visual hierarchy
- Works for any product, not just Backpack — the slug pattern is generic
- SauceDemo itself provides these attributes, signaling their intent for automation

---

### Fallback Strategy — XPath with Text Matching (Acceptable)

```xpath
//div[@class='inventory_item']
  [.//div[@class='inventory_item_name' and text()='Sauce Labs Backpack']]
  //button[contains(@class,'btn_inventory')]
```

**In code (ProductsPage.java):**
```java
private static final String ADD_TO_CART_FALLBACK_XPATH =
    "//div[@class='inventory_item']" +
    "[.//div[@class='inventory_item_name' and text()='%s']]" +
    "//button[contains(@class,'btn_inventory')]";

public void addProductToCartFallback(String productName) {
    By fallback = By.xpath(String.format(ADD_TO_CART_FALLBACK_XPATH, productName));
    click(fallback);
}
```

**Why it's acceptable but less ideal:**
- Still avoids index-based selection
- Still avoids absolute XPath chains
- Text matching is fairly stable across refactors
- However, relies on `class` names (`inventory_item`, `btn_inventory`) which could change with CSS updates
- More verbose and harder to read/maintain

---

### What was avoided

| Anti-pattern | Why avoided |
|---|---|
| `By.xpath("(//button[@class='btn_primary'])[1]")` | Index-based — breaks when products reorder |
| `By.xpath("/html/body/div[2]/div/div[2]/div/div[1]/div/div[3]/button")` | Absolute XPath — breaks on any DOM change |
| `By.className("btn_primary")` | Ambiguous — matches all "Add to cart" buttons |

---

## Database Testing with Automation

> SauceDemo does not provide database access. The design below represents how DB validation would integrate with a real backend.

### DB Connection Utility

Located at `src/test/java/support/DBConnectionUtil.java`

```java
DBConnectionUtil db = new DBConnectionUtil();

// Execute a query
List<Map<String, Object>> rows = db.executeQuery(
    "SELECT * FROM orders WHERE user_email = ? AND status = ?",
    "standard_user@test.com", "COMPLETED"
);

// Always close
db.close();
```

Config-driven — reads `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` from environment/config. No credentials in code.

---

### DB Validation Pseudocode — UI + DB Integration

```java
// SCENARIO: After completing checkout, verify order is persisted in the DB

// Step 1: UI places the order and captures an order ID from confirmation page
String orderId = checkoutPage.getOrderId(); // e.g., "ORDER-12345"

// Step 2: Handle eventual consistency — retry polling for DB record
DBConnectionUtil db = new DBConnectionUtil();
boolean orderFound = WaitUtils.retryUntilTrue(() -> {
    List<Map<String, Object>> results = db.executeQuery(
        "SELECT id, status, total FROM orders WHERE reference_id = ?",
        orderId
    );
    return !results.isEmpty() && "COMPLETED".equals(results.get(0).get("status"));
}, 10, 2000); // 10 retries, 2s apart = up to 20s wait

// Step 3: Assert DB state
assert orderFound : "Order " + orderId + " not found in DB within timeout";

// Sample SQL queries:

// Verify order exists
// SELECT id, user_id, status, total FROM orders WHERE reference_id = 'ORDER-12345';

// Verify order items
// SELECT oi.product_id, p.name, oi.quantity, oi.unit_price
// FROM order_items oi
// JOIN products p ON oi.product_id = p.id
// WHERE oi.order_id = (SELECT id FROM orders WHERE reference_id = 'ORDER-12345');

// Verify user session (audit)
// SELECT action, timestamp FROM audit_log WHERE user_id = 1 AND action = 'CHECKOUT'
// ORDER BY timestamp DESC LIMIT 1;

// Step 4: Cleanup (test isolation)
db.executeUpdate("DELETE FROM order_items WHERE order_id = (SELECT id FROM orders WHERE reference_id = ?)", orderId);
db.executeUpdate("DELETE FROM orders WHERE reference_id = ?", orderId);
db.close();
```

### Isolation Strategy
- Each test run uses unique test data (unique email / username) to avoid collision
- DB cleanup runs in an `@After` hook scoped to scenarios tagged `@db-validation`
- Transactions can be rolled back instead of deleted for faster teardown

### Eventual Consistency Handling
`WaitUtils.retryUntilTrue()` polls the DB condition up to N times with a configurable interval. This avoids `Thread.sleep()` while handling async writes (message queues, async services).

---

## Engineering Notes

### 1. Why this framework structure?

The structure mirrors the BDD separation of concerns:
- `/features` — business-readable spec (owned by product/QA)
- `/steps` — translation layer between Gherkin and code
- `/pages` — technical UI abstraction (owned by automation engineers)
- `/support` — cross-cutting infrastructure (driver, waits, DB)
- `/config` — environment-specific values isolated from logic
- `/testdata` — fixture data as JSON for easy maintenance without code changes

This structure means product managers can read and modify feature files, while engineers maintain page objects — each layer has a clear owner.

### 2. How does your wait strategy prevent flakiness?

All waits use `WebDriverWait` with `ExpectedConditions`:
- `waitForVisibility` — waits for element in DOM and visible on screen
- `waitForClickability` — waits for visible + enabled (prevents StaleElement)
- `waitForUrlContains` — gates page transitions before interacting

**Key choices:**
- `implicitlyWait` is set to `0` to avoid mixing implicit and explicit waits (which causes unpredictable timeouts)
- Polling interval is 300ms (not default 500ms) for faster response
- No `Thread.sleep()` anywhere except the DB retry utility, where a controlled interval is the correct tool

### 3. How does your locator strategy improve stability?

Using `data-test` attributes as primary locators means:
- Locators are immune to CSS changes (class renames, Tailwind purges, theme changes)
- Locators are immune to DOM restructuring (adding wrapper divs, changing hierarchy)
- Locators communicate intent — `data-test="add-to-cart-sauce-labs-backpack"` is self-documenting
- Dynamic slug generation (`productName.toLowerCase().replace(" ", "-")`) makes the strategy extensible to all products without new locators

### 4. How would you scale to 50+ scenarios?

- **Tags** — `@smoke`, `@regression`, `@negative`, `@db-validation` for selective runs
- **Parallel execution** — enable `cucumber.execution.parallel.enabled=true` in `junit-platform.properties`. `ThreadLocal<WebDriver>` in `DriverFactory` ensures thread safety
- **Page Object reuse** — all scenarios for the same page share one page object, reducing maintenance
- **Shared step definitions** — generic steps like `I login as a "standard_user"` are reused across scenarios
- **Scenario Outlines** — data-driven tests use `Examples` tables to run one scenario across multiple inputs
- **Test data** — JSON fixtures in `/testdata` can be extended without touching step code
- **CI matrix** — GitHub Actions matrix strategy allows running across Chrome/Firefox/Edge in parallel

### 5. How would you execute this in CI/CD?

See `.github/workflows/ci.yml`. The pipeline:
1. Checks out code
2. Sets up Java 11
3. Caches Maven dependencies
4. Installs Chrome headless
5. Runs `@smoke` suite in headless mode (fast gate, ~5 min)
6. Uploads HTML and Extent reports as artifacts
7. Uploads screenshots on failure

For full regression: replace the tag filter with `@regression` in a scheduled nightly job.  
DB secrets are stored as GitHub Secrets — never in code or `.env` files committed to git.

### 6. Two improvements with more time

**1. Scenario Outline for login negative cases**  
The three negative login scenarios could be collapsed into one `Scenario Outline` with an `Examples` table, reducing duplication and making it trivial to add new invalid credential combinations.

**2. API-level test data setup**  
Instead of navigating the UI to set up pre-conditions (e.g., having items already in cart), a REST client (RestAssured) could set state via API calls before the UI scenario begins. This makes tests faster and more isolated.

---