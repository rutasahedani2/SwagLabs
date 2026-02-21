@smoke @regression
Feature: End-to-End Purchase Flow
  As a registered user
  I want to purchase a product on SauceDemo
  So that I can complete a successful order

  Background:
    Given I am on the SauceDemo login page

  @happy-path
  Scenario: Successful purchase of a single product
    Given I login as a "standard_user"
    When I add "Sauce Labs Backpack" to the cart
    Then the cart badge should show "1"
    When I navigate to the cart
    And I proceed to checkout
    And I fill checkout details with "standard" customer data
    And I complete the order
    Then I should see the order confirmation page
    And the confirmation message should be "Thank you for your order!"
