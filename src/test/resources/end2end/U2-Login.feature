#Feature: U2 - Log in to Home Helper
#
#  Scenario: AC1 - View Sign In button on the home page
#    Given I am on the home page
#    Then it includes a button labelled "Sign In"
#
#  Scenario: AC2 - Successful login with valid credentials
#    Given I am on the login form
#    And I enter an email address and its corresponding password for an account that exists on the system
#    When I click the "Sign In" button
#    Then I am taken to the main page of the application
#
#  Scenario: AC3- Navigate to registration page
#    Given I am on the login form
#    When I click a highlighted link with the text "Not registered? Create an account"
#    Then I am taken to the registration page
#
#  Scenario Outline: AC4,5,6 - Display login errors for invalid credentials or malformed email address
#    Given I am on the login form
#    When I enter email as "<Email>"
#    And I enter Password as "<Password>"
#    And I click the "Sign In" button
#    Then an error message is shown saying "<Error Message>"
#    Examples:
#      | Email             | Password | Error Message                                            |
#      | #$%$#5            | P@ssw0rd | Email address must be in the form `jane@doe.nz`          |
#      | user@             | P@ssw0rd | Email address must be in the form `jane@doe.nz`          |
#      | @domain.com       | P@ssw0rd | Email address must be in the form `jane@doe.nz`          |
#      | user@@domain.com  | P@ssw0rd | Email address must be in the form `jane@doe.nz`          |
#      | user @domain.com  | P@ssw0rd | Email address must be in the form `jane@doe.nz`          |
#      | user@domain       | P@ssw0rd | Email address must be in the form `jane@doe.nz`          |
#      | janedoe@gmail.com | P@ssw0rd | The email address is unknown, or the password is invalid |
#      | janedoe@gmail.com |          | The email address is unknown, or the password is invalid |
#      | johndoe@gmail.com | P@ssw0rd | The email address is unknown, or the password is invalid |
#
#  Scenario: AC7 - Cancel login and return to home page
#    Given I am on the login form
#    When I click the "Cancel" button
#    Then I am taken back to the system's home page