@smoke @regression
Feature: Login Functionality
  As a user
  I want to login to SauceDemo
  So that I can access the products page

  Background:
    Given I am on the SauceDemo login page

  @happy-path
  Scenario: Successful login with valid credentials
    Given I login as a "standard_user"
    Then I should be on the products page

  @negative
  Scenario: Invalid login shows authentication error
    When I attempt login with username "invalid_user" and password "wrong_password"
    Then I should see the error message "Epic sadface: Username and password do not match any user in this service"
    And I should remain on the login page

  @negative
  Scenario: Login with locked out user
    When I attempt login with username "locked_out_user" and password "secret_sauce"
    Then I should see the error message "Epic sadface: Sorry, this user has been locked out."
    And I should remain on the login page

  @negative
  Scenario: Login with empty credentials
    When I attempt login with username "" and password ""
    Then I should see the error message "Epic sadface: Username is required"
    And I should remain on the login page
