@dice-den

Feature: Dice Den

  Background:
    Given I am logged in as a user

  Scenario: AC1 - Game UI Elements
    When I navigate to the dice den page
    Then I see an input area to enter a wager amount, a “Roll” button, my current ticket balance, my current points balance, a slider ranging from 1 to 99, and a displayed win chance.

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

  Scenario: AC4 - Slider Increased (Higher Risk, Higher Reward)
    When I navigate to the dice den page
    And I adjust the slider to a higher value
    Then I see that the win chance decreases because rolling a number greater than or equal to a higher threshold on a 100-sided dice is less likely, and the potential net gain on a win increases to reflect the higher risk.

  Scenario: AC5 - Slider Decreased (Lower Risk, Lower Reward)
    When I navigate to the dice den page
    And I adjust the slider to a lower value
    Then I see that the win chance increases.

  Scenario: AC6 - Tool tip visible
    When I navigate to the dice den page
    Then I can see an i button that when hovered over has help text explaining how the game works

  Scenario: AC8 - No Tickets, Cannot Roll
    Given I have 0 tickets
    When I click the Roll button
    Then the roll is blocked, and I see an error message similar to “You need at least 1 ticket to roll”

  Scenario: AC9 - Roll Execution With Tickets and Points
    Given I have at least 1 ticket and have selected a wagered point amount that is less than or equal to my current point balance
    When I press “Roll”
    Then 1 ticket is deducted from my balance, the selected points are deducted from my total, and a smooth rolling animation begins.

  Scenario: AC14 - Winnings Flooring Information
    When I navigate to the dice den page
    Then I can see a message informing me that my final winnings will be floored.