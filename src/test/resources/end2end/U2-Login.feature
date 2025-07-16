Feature: U2 - Log in to Home Helper

  Scenario: View Sign In button on the home page
    Given I connect to the system's main URL
    When I see the home page
    Then it includes a button labelled "Sign In"

  Scenario: Successful login with valid credentials
    Given I am on the login form
    And I enter an email address and its corresponding password for an account that exists on the system
    When I click the "Sign In" button
    Then I am taken to the main page of the application

  Scenario: Navigate to registration page
    Given I am on the login form
    When I click a highlighted link with the text "Not registered? Create an account"
    Then I am taken to the registration page

  Scenario: Display error for malformed or empty email address
    Given I am on the login form
    And I enter a malformed or empty email address
    When I click the "Sign In" button
    Then an error message tells me "Email address must be in the form ‘jane@doe.nz’"

  Scenario: Display error for unknown email address
    Given I am on the login form
    And I enter an email address that is unknown to the system
    When I click the "Sign In" button
    Then an error message tells me "The email address is unknown, or the password is invalid"

  Scenario: Display error for empty or wrong password
    Given I am on the login form
    And I enter an empty password or the wrong password for the corresponding email address
    When I click the "Sign In" button
    Then an error message tells me "The email address is unknown, or the password is invalid"

  Scenario: Cancel login and return to home page
    Given I am on the login form
    When I click the "Cancel" button
    Then I am taken back to the system's home page