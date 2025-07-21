Feature: U2 - Log in to Home Helper
 # right?
  Scenario: View Sign In button on the home page
    Given I am on the home page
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

  Scenario Outline: Display login errors for invalid credentials or malformed email address
    Given I am on the login form
    When I enter Email as "<Email>"
    And I enter Password as "<Password>"
    And I click the "Sign In" button
    Then an error message for the image tells me "<Error Message>"
    Examples:
      | Email             | Password | Error Message                                            |
      |                   | P@ssw0rd | Email address must be in the form 'jane@doe.nz'          |
      | user@             | P@ssw0rd | Email address must be in the form 'jane@doe.nz'          |
      | @domain.com       | P@ssw0rd | Email address must be in the form 'jane@doe.nz'          |
      | user@@domain.com  | P@ssw0rd | Email address must be in the form 'jane@doe.nz'          |
      | user @domain.com  | P@ssw0rd | Email address must be in the form 'jane@doe.nz'          |
      | user@domain       | P@ssw0rd | Email address must be in the form 'jane@doe.nz'          |
      | janedoe@gmail.com | P@ssw0rd | The email address is unknown, or the password is invalid |
      | janedoe@gmail.com |          | The email address is unknown, or the password is invalid |
      | johndoe@gmail.com | P@ssw0rd | The email address is unknown, or the password is invalid |

  Scenario: Cancel login and return to home page
    Given I am on the login form
    When I click the "Cancel" button
    Then I am taken back to the system's home page