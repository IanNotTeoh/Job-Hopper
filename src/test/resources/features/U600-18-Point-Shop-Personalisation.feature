@point-shop-personalisation
Feature: Point Shop Personalisation

  Scenario: AC3 - Ticket & Point Display
    Given I am logged in as a user
    When I navigate to the points shop page
    Then I can see my current balance of points and tickets displayed on the page

  Scenario: AC4 - Theme & Ticket Tabs
    Given I am logged in as a user
    When I navigate to the points shop page
    Then I can see two tabs for different purchasable elements labelled  “Themes” and “Tickets”

  Scenario: Point Shop Navigation
    Given I can see the navigation bar
    When I click on the profile dropdown element that says “Point Shop”
    Then I am taken to a points shop page.

  Scenario: AC6 - Tickets Purchase Display
    Given I navigate to the points shop page
    When I click on the “Tickets” tab
    Then I can see a reusable purchasable option to buy more tickets to gamble with

  Scenario: AC7 - Buy Button
    Given I navigate to the points shop page
    When I see any purchasable item
    Then I can see a “Buy” button for that item