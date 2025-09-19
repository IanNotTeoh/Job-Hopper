@lottery-wheel
Feature: Lottery Wheel

  Background:
    Given I am logged in as a user

  Scenario: AC3.1 - Points are displayed
    Given I have 50 points
    When I navigate to the Rabbit Hole page
    Then I see that my current points balance is 50

  Scenario: AC3.2 - Tickets are displayed
    Given I have 2 tickets
    When I navigate to the Rabbit Hole page
    Then I see that my current ticket balance is 2

  Scenario: AC4 - Award daily free tickets
    Given it is a new calendar day
    When I log in for the first time that day
    Then I automatically receive 2 free tickets

  Scenario: AC5 - Requires at least one ticket to spin
    Given I have 50 points
    And I wagered "10" points
    When I press spin
    Then I see a spin error message in Json "You need at least 1 ticket to play"

  Scenario: AC6 - Ticket is deducted on spin
    Given I have 50 points
    And I have 1 tickets
    And I wagered "10" points
    When I press spin
    Then one ticket is deducted from my account and my current balance is 0 tickets

  Scenario: AC7.1 - Result of the negative spin is shown and point balance is updated
    Given I have 50 points
    And I have 1 tickets
    And I wagered "10" points
    When I rolled a 0x
    Then the spin result is displayed as "You rolled a 0x, you've lost 10.00 points."
    And my point balance is updated to 40

  Scenario: AC7.2 - Result of the positive spin is shown and point balance is updated
    Given I have 50 points
    And I have 1 tickets
    And I wagered "10" points
    When I rolled a 2x
    Then the spin result is displayed as "You rolled a 2x, you've gained 10.00 points."
    And my point balance is updated to 60

  Scenario: AC8 - Loss points added to jackpot pool
    Given I have 50 points
    And I have 1 tickets
    And I wagered "10" points
    When I rolled a 0x
    Then 10 points are added to the jackpot pool

  Scenario: AC10 - Jackpot pool added to user on jackpot
    Given I have 50 points
    And I have 1 tickets
    And I wagered "10" points
    And the jackpot pool is currently 10000 points
    When I rolled a jackpot
    Then my point balance is updated to 10050
    And the jackpot pool resets to zero

  Scenario: AC11 - Jackpot pool displayed on jackpot page
    Given the jackpot pool is currently 6000 points
    When I navigate to the Rabbit Hole page
    Then the current jackpot prize pool amount is displayed

  Scenario Outline: AC12 - Wager must be at least one point and can have up to two decimal places
    Given I have 50 points
    And I have 1 tickets
    And I wagered <numPoints> points
    When I press spin
    Then I see a spin error message in Json "Your wager must be a non-zero positive whole number"
    Examples:
      | numPoints |
      | "0"       |
      | "-10"     |
      | "3.123"   |
      | "0.12"    |
      | "1.0000"  |

  Scenario: AC13 - Wager must not exceed current point balance
    Given I have 10 points
    And I have 1 tickets
    And I wagered "11" points
    When I press spin
    Then I see a spin error message in Json "Your wager must not exceed your current balance or exceed the limit of 999,999,999,999,999"

  Scenario: AC15-
    Given there is an existing job posted by another user
    And I have already applied for a job
    And I have been accepted
    When The job is marked as completed
    Then I receive a ticket