@carrot-cache
Feature: Carrot Cache

  Background:
    Given I am logged in as a user

  Scenario: AC1.1 - Points are displayed
    Given I have 50 points
    When I navigate to the Carrot Cache page
    Then I see that my current points balance is 50

  Scenario: AC1.2 - Tickets are displayed
    Given I have 2 tickets
    When I navigate to the Carrot Cache page
    Then I see that my current ticket balance is 2