@dice-den

Feature: Dice Den

  Background:
    Given I am logged in as a user

  Scenario: AC1 - Game UI Elements
    When I navigate to the dice den page
    Then I see an input area to enter a wager amount, a “Roll” button, my current ticket balance, my current points balance, a slider ranging from 2 to 98, and a displayed win chance.

  Scenario Outline: AC2 - Invalid Wager Type
    When I navigate to the dice den page
    And I enter an invalid wager of <wager> (not a positive whole number of at least one point) and try to start the dice den game.
    Then I receive an error and the dice den game does not start.
    Examples:
      | wager    |
      | "0"      |
      | "-10"    |
      | "3.123"  |
      | "hello"  |
      | "1.0000" |

  Scenario: AC3 - Invalid Wager, too large
    When I navigate to the dice den page
    And I enter a wager larger than my current point balance and try to start the dice den game
    Then I receive an error and the dice den game does not start.

  Scenario: AC4/5 - Slider Changed
    When I navigate to the dice den page
    And I adjust the slider to a value 70
    Then I see that the win chance changes to 70.

  Scenario: AC6 - Tool tip visible
    When I navigate to the dice den page
    Then I can see an i button that when hovered over has help text explaining how the game works

  Scenario: AC8 - No Tickets, Cannot Roll
    Given I have 0 tickets
    When I click the Roll button
    Then the roll is blocked, and I see an error message similar to "You need at least 1 ticket to play"
#this fails
  Scenario: AC9 - Roll Execution With Tickets and Points
    Given I have at least 1 ticket and have selected a wagered point amount that is less than or equal to my current point balance
    When I click the Roll button
    Then 1 ticket is deducted from my balance, the selected points are deducted from my total, and a smooth rolling animation begins.

  Scenario: AC10 - Roll outcome display
    Given I have at least 1 ticket and have selected a wagered point amount that is less than or equal to my current point balance
    When I click the Roll button
    Then The number from 2 - 98 that was randomly (or seemingly randomly) selected is displayed and my point balance is updated.

  Scenario: AC14 - Winnings Rounded Information
    When I navigate to the dice den page
    Then I can see a message informing me that my final winnings will be rounded down.