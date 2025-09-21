@lucky-warren

Feature: Lucky Warren

Background:
  Given I am logged in as a user

Scenario: AC1 - Loading lucky warren page
  Given I am on the Rabbit Hole page
  When I click on the Lucky Warren game card
  Then I can see my current ticket and point balance

Scenario Outline: AC3 - Invalid Wager Type
  Given I am on the Lucky Warren page
  When I enter an invalid wager of <wager> (not a positive whole number of at least one point) and try to start the game.
  Then I receive an error and the game does not start.
  Examples:
    | wager     |
    | "0"       |
    | "-10"     |
    | "3.123"   |
    | "hello"    |
    | "1.0000"  |

Scenario: AC4 - Invalid Wager, too large
  Given I am on the Lucky Warren page
  When I enter a wager larger than my current point balance and try to start the game
  Then I receive an error and the game does not start.

Scenario: AC5 - Insufficient Tickets
  Given I have no tickets
  When I start the game
  Then I receive an error and the game does not start.

Scenario: AC8 - Starting Game Without Selection
  Given I am on the Lucky Warren page
  When I have not selected any numbers
  And I start the game
  Then I receive an error and the game does not start.

Scenario: AC9: Blue Sky Scenario
  Given I have at least one ticket, a valid wager, and have selected at least one number
  When I start the game
  Then My ticket and wager are deducted and the round begins.

Scenario: AC18 - Loading lucky warren page
  Given I am on the Rabbit Hole page
  When I click on the Lucky Warren game card
  Then I am taken to the Lucky Warren page