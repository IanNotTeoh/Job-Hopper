Feature:  Deleting my own renovation records

  Background:
    Given I am logged in with email "cucumbertestemail@gmail.com" and password "1234Test!" on an account with at least one renovation record
#    And My account has at least one renovation record

  @AC3
  Scenario: AC3 - Delete confirmation deletes record
    Given I see a confirmation prompt asking Are you sure you want to delete this renovation record?
    When I click the Delete button
    Then The renovation record is permanently deleted
    And I am redirected back to the My Renovations page

  @AC4
  Scenario: AC4 - Delete cancellation does not delete record
    Given I see a confirmation prompt asking Are you sure you want to delete this renovation record?
    When I click the Cancel button
    Then The renovation record is not deleted
    And I am returned back to the My Renovations page

  @AC5
  Scenario: AC5 - Deleted record no longer visible
    Given The renovation record has been permanently deleted
    When I am redirected back to the My Renovations page
    Then The deleted renovation record is no longer visible in the list of renovation records