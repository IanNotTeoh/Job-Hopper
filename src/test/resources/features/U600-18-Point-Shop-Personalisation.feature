@point-shop-personalisation
Feature: Point Shop Personalisation
  Scenario: AC2 - Point Shop Navigation
    Given I am logged in as a user
    And I view the renovation record details page
    And I can see the navigation bar
    When I click on the profile dropdown element that says “Point Shop”
    Then I go to the points shop page.

  Scenario: AC3 - Ticket & Point Display
    Given I am logged in as a user
    When I go to the points shop page.
    Then I can see my current balance of points and tickets displayed on the page

  Scenario: AC4 - Theme & Ticket Tabs
    Given I am logged in as a user
    When I go to the points shop page.
    Then I can see two tabs for different purchasable elements labelled  “Themes” and “Tickets”

  Scenario: AC6 - Tickets Purchase Display
    Given I am logged in as a user
    And I go to the points shop page.
    When I click on the “Tickets” tab
    Then I can see a reusable purchasable option to buy more tickets to gamble with

  Scenario: AC7 - Buy Button
    Given I am logged in as a user
    And I go to the points shop page.
    When I see any purchasable item
    Then I can see a “Buy” button for that item