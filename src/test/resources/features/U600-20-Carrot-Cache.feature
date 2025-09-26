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

  Scenario Outline: AC2 - Wager must be at least one point and can have up to two decimal places
    Given I have 50 points
    And I have 1 tickets
    And I wagered <numPoints> points
    When I press bet on carrot cache
    Then I see a carrot wager error message in Json "Your wager must be a non-zero positive whole number"
    Examples:
      | numPoints |
      | "0"       |
      | "-10"     |
      | "3.123"   |
      | "0.12"    |
      | "1.0000"  |

  Scenario Outline: AC3 - Wager must not exceed current point balance
    Given I have 10 points
    And I have 1 tickets
    And I wagered <numPoints> points
    When I press bet on carrot cache
    Then I see a carrot wager error message in Json "Your wager must not exceed your current balance or exceed the limit of 999,999,999,999,999"
    Examples:
      | numPoints         |
      | "11"              |
      | "999999999999999" |

  Scenario: AC4 - Requires at least one ticket to bet on carrot wager
    Given I have 50 points
    And I wagered "10" points
    When I press bet on carrot cache
    Then I see a carrot wager error message in Json "You need at least 1 ticket to play"

  Scenario: AC6.1 - Ticket is deducted on bet
    Given I have 50 points
    And I have 1 tickets
    And I wagered "10" points
    When I press bet on carrot cache
    Then one ticket is deducted from my account and my current balance is 0 tickets

  Scenario: AC6.2 - Wager amount is deducted on bet
    Given I have 50 points
    And I have 1 tickets
    And I wagered "10" points
    When I press bet on carrot cache
    Then my point balance is updated to 40 after submitting the carrot cache wager

  Scenario: AC7.1 – Carrot is revealed
    Given I bet 5.00 points and the Carrot Cache game has started
    When I click a tile that contains a "carrot"
    Then that tile is revealed as a "carrot"

  Scenario: AC7.2 – Bomb is revealed
    Given I bet 5.00 points and the Carrot Cache game has started
    When I click a tile that contains a "bomb"
    Then that tile is revealed as a "bomb"

  Scenario: AC8 – Lost game
    Given I bet 5.00 points and the Carrot Cache game has started
    When I click a tile that contains a "bomb"
    Then all tiles are revealed
    And the game is finished

  Scenario: AC9 – Click carrot increases winnings
    Given I bet 5.00 points and the Carrot Cache game has started
    And my current winnings are 100.00
    When I click a tile that contains a "carrot"
    Then my displayed winnings increase to be greater than 100.00
    And the game remains in progress

  Scenario: AC10 - Cashout or Win
    Given the game has started
    When I click the cashout button
    Then the current winnings is added to my point balance and the game ends

  Scenario: AC17 - Floor message
    When I navigate to the Carrot Cache page
    Then I can see a message informing me that my final winnings will be floored.