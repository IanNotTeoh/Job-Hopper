@User-Point-Level
Feature: User-Point-Level

  Scenario: AC1 - Level displayed
    Given I am logged in as a user
    When I go to my profile page,
    Then I can see my current level

    Scenario: AC5 -
      Given I am logged in as a user
      When My points increase
      Then my level increases
