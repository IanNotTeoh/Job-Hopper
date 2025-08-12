Feature: U4 - Edit User Profile

  Background:
    Given I am on the login form
    And I enter an email address and its corresponding password for an account that exists on the system
    When I click the "Sign In" button
    Then I am taken to the main page of the application

  Scenario: AC1 - View Edit Profile
    Given I am on my user profile page
    When I click the "Edit" button
    Then I see the edit profile form with the following details prepopulated
      | First name | Jane                 |
      | Last name  | Doe                  |
      | Email      | jane.doe@example.com |
    And my password field is empty
#
#  Scenario: AC2 - Correctly save edited details and redirect to profile page
#    Given I am on the edit profile form
#    When I enter valid values for my first name, last name, and email address
#      | Field      | Value                |
#      | First name | Jane                 |
#      | Last name  | Doe                  |
#      | Email      | jane.doe@example.com |
#    And I click the "Submit" button
#    Then My new details are saved
#    And I am taken back to my profile page
#
#  Scenario Outline: AC3,4, - Reject empty, invalid or long first or last name inputs
#    Given I am on the edit profile form
#    When I enter "<Name>" as "<Value>"
#    And I click the "Submit" button
#    Then An error message tells "<Error Message>"
#    And no changes are saved
#    Examples:
#      | Name       | Value | Error Message                                                        |
#      | First Name |       | First name cannot be empty                                           |
#      | Last Name  |       | Last name cannot be empty                                            |
#      | First Name | 1e4   | First name must only include letters, spaces, hyphens or apostrophes |
#      | Last Name  | #!    | Last name must only include letters , spaces, hyphens or apostrophes |
#      | First Name | Aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa | First name must be 64 characters long or less |
#      | Last Name  | Aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa | Last name must be 64 characters long or less  |
#
#  Scenario Outline: AC5 - Reject invalid email inputs
#    Given I am on the edit profile form
#    When I enter Email as "<Email>"
#    And I click the "Submit" button
#    Then An error message tells "Email address must be in the form ‘jane@doe.nz’"
#    And no changes are saved
#    Examples:
#      | Email            |
#      | user@            |
#      | @domain.com      |
#      | user@@domain.com |
#      | user @domain.com |
#      | user@domain      |
#
#  Scenario: AC6 - Reject email already in use
#    Given I am on the edit profile form
#    And another user exists with the email "email@example.com"
#    When I enter Email as "email@example.com"
#    And I click the "Submit" button
#    Then An error message tells "This email address is already in use"
#    And no changes are saved
#
#  Scenario: AC7 - Cancel edit profile
#    Given I am on the edit profile form
#    When I click the "Cancel" button
#    Then I am taken back to my profile page
#    And no changes have been made to my profile