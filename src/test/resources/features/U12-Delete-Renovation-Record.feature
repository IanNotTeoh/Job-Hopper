Feature:  Deleting my own renovation records

  Background:
    Given I am logged in with email "testrecords@gmail.com" and password "1234Test!"

  @AC1
  Scenario: AC1 - View delete button on owned renovations page
    Given I am on the \'My Renovations\' page
    When I see a list of my owned renovation records
    Then I see a \'Delete\' button next to each renovation record

  @AC2
  Scenario: AC2 - Confirmation prompt when clicking Delete button
    Given I am on the \'My Renovations\' page
    When I click the \'Delete\' button next to a renovation record
    Then I see a confirmation prompt asking \'Are you sure you want to delete this renovation record?\'
    And I see a \'Cancel\' button and a \'Delete\' button

  @AC3
  Scenario: AC3 - Delete confirmation deletes record
    Given I see a confirmation prompt asking \'Are you sure you want to delete this renovation record?\'
    When I click the \'Delete\' button
    Then The renovation record is permanently deleted
    And I am redirected back to the \'My Renovations\' page

  @AC4
  Scenario: AC4 - Delete cancellation does not delete record
    Given I see a confirmation prompt asking \'Are you sure you want to delete this renovation record?\'
    When I click the \'Cancel\' button
    Then The renovation record is not deleted
    And I am redirected back to the \'My Renovations\' page

  @AC5
  Scenario: AC5 - Deleted record no longer visible
    Given The renovation record is permanently deleted
    When I am redirected back to the \'My Renovations\' page
    Then The deleted renovation record is no longer visible in the list of renovation records