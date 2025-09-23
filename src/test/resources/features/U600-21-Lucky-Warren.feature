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
      | wager    |
      | "0"      |
      | "-10"    |
      | "3.123"  |
      | "hello"  |
      | "1.0000" |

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

  Scenario: AC9 - Blue Sky Scenario
    Given I have at least one ticket, a valid wager, and have selected at least one number
    When I start the game
    Then My ticket and wager are deducted and the round begins.

  Scenario Outline: AC10 - Selected Number Colour Matching
    Given the system will draw "<drawn>"
    When I select numbers "<selections>"
    And I start the game
    Then the drawn numbers are revealed in a style that distinguishes them from my selections, and matches are highlighted separately
    Examples:
      | selections             | drawn                        |
      | [1,2,3,4,5,6,7,8,9,10] | [15,8,22,3,19,10,5,2,1,7]    |
      | [4,5,6]                | [4,9,11,22,30,5,27,14,33,6]  |
      | [23,34,1,6,3,17]       | [40,6,17,18,21,1,3,14,8,9]   |
      | [6,9,17,40,2]          | [6,9,2,12,15,20,21,23,25,30] |

  Scenario Outline: AC11 - show match count and winnings according to pay table
    Given the system will draw "<drawn>"
    When I select numbers "<selections>"
    And I start the game
    Then I see <matchCount> matches
    And the multiplier is <multiplier>
    And the raw winnings are <rawWinnings> and the applied winnings are <appliedWinnings>
    Examples:
      | selections             | drawn                        | matchCount | multiplier | rawWinnings | appliedWinnings |
      | [1,2,3,4,5,6,7,8,9,10] | [15,8,22,3,19,10,5,2,1,7]    | 7          | 5          | 250         | 200             |
      | [4,5,6]                | [4,9,11,22,30,5,27,14,33,6]  | 3          | 3          | 150         | 100             |
      | [23,34,1,6,3,17]       | [40,6,17,18,21,1,3,14,8,9]   | 4          | 1          | 50          | 0               |
      | [6,9,17,40,2]          | [6,9,2,12,15,20,21,23,25,30] | 3          | 0.5        | 25          | -25             |

  Scenario Outline: AC12 - Points updated, success message shown & game board reset
    Given the system will draw "<drawn>"
    When I select numbers "<selections>"
    And I start the game
    Then I see <matchCount> matches
    And the multiplier is <multiplier>
    And the raw winnings are <rawWinnings> and the applied winnings are <appliedWinnings>
    And I can see my updated points and a success message is shown and the game board is reset for the next round.
    Examples:
      | selections             | drawn                       | matchCount | multiplier | rawWinnings | appliedWinnings |
      | [1,2,3,4,5,6,7,8,9,10] | [15,8,22,3,19,10,5,2,1,7]   | 7          | 5          | 250         | 200             |
      | [4,5,6]                | [4,9,11,22,30,5,27,14,33,6] | 3          | 3          | 150         | 100             |

  Scenario: AC13 - Points not updated, lose message shown & game board reset
    Given the system will draw "[15,8,22,3,19,10,5,2,1,7]"
    When I select numbers "[4]"
    And I start the game
    Then I see 0 matches
    And the multiplier is 0
    And the raw winnings are 0 and the applied winnings are -50
    And I can see my updated points and a success message is shown and the game board is reset for the next round.

  Scenario: AC15 - Start button locking
    Given I start the game
    When The round is active
    Then The start control is disabled until the round finishes.

  Scenario: AC16 - Start button unlocking
    Given A round has finished
    When results are displayed
    Then the start control is re-enabled so I can play again.

  Scenario Outline: AC17 - payout computed from wager and pay table multiplier
    Given the system will draw "<drawn>"
    When I select numbers "<selections>"
    And I start the game
    Then the multiplier is <multiplier>
    And the raw winnings are <rawWinnings> and the applied winnings are <appliedWinnings>
    Examples:
      | selections | drawn                          | multiplier | rawWinnings | appliedWinnings |
      | [5,20]     | [7,12,18,22,5,24,30,35,37,40]  | 0.1        | 5           | -45             |
      | [8,29,10]  | [12,18,29,8,10,24,30,31,33,37] | 3          | 150         | 100             |


  Scenario: AC18 - Loading lucky warren page
    Given I am on the Rabbit Hole page
    When I click on the Lucky Warren game card
    Then I am taken to the Lucky Warren page