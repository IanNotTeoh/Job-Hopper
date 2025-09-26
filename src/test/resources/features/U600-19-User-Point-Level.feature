@User-Point-Level
Feature: User-Point-Level

  Scenario: AC1 - Level displayed
    Given I am logged in as a user
    When I go to my profile page,
    Then I can see my current level

  Scenario Outline: AC2 - Tooltip and levels explanation
    Given I am logged in as a user
    And I am level <level>
    When I go to my profile page,
    Then I can see my level <level> with a tooltip next to it explaining how it works

    Examples:
      | level |
      | 2     |
      | 5     |
      | 10    |

  Scenario Outline: AC3 - Daily tickets adjust to level
    Given I am level <level>
    When I level up by one
    Then I receive one additional daily ticket
    Examples:
    | level |
    | 2     |
    | 5     |
    | 10    |

  Scenario: AC5 -
    Given I am logged in as a user
    When My points increase
    Then my level increases
