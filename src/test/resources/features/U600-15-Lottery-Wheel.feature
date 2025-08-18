@lottery-wheel
Feature: Lottery Wheel

  Background:
    Given I am logged in as a user

  Scenario: AC4 - Award daily free tickets
    Given it is a new calendar day
    When I log in for the first time that day
    Then I automatically receive 2 free tickets

  Scenario: AC7.1 - Result of the negative spin is shown and point balance is updated
    Given I have 50 points
    And I wagered 10 points
    When I rolled a 0x
    Then the spin result is displayed as "You rolled a 0x, you've lost 10 points."
    And my point balance is updated to 40

  Scenario: AC7.2 - Result of the positive spin is shown and point balance is updated
    Given I have 50 points
    And I wagered 10 points
    When I rolled a 2x
    Then the spin result is displayed as "You rolled a 2x, you've gained 10 points."
    And my point balance is updated to 60

  Scenario: AC8 - Loss points added to jackpot pool
    Given I have 50 points
    And I wagered 10 points
    When I rolled a 0x
    Then 10 points are added to the jackpot pool

  Scenario: AC10 - Jackpot pool added to user on jackpot
    Given I have 50 points
    And I wagered 10 points
    And the jackpot pool is currently 10000 points
    When I rolled a jackpot
    Then my point balance is updated to 10050
    And the jackpot pool resets to zero

  Scenario: AC11 - Jackpot pool displayed on jackpot page
    Given the jackpot pool is currently 6000 points
    When I navigate to the Rabbit Hole page
    Then the current jackpot prize pool amount is displayed

  Scenario: AC15-
    Given there is an existing job posted by another user
    And I have already applied for a job
    And I have been accepted
    When The job is marked as completed
    Then I receive a ticket