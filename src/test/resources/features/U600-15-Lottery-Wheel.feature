@lottery-wheel
Feature: Lottery Wheel

  Background:
    Given I am logged in as a user

  Scenario: AC4 - Award daily free tickets
    Given it is a new calendar day
    When I log in for the first time that day
    Then I automatically receive 2 free tickets