@point-shop-personalisation
Feature: Point Shop Personalisation

  Background:
    Given I am logged in as a user

  Scenario: AC2 - Point Shop Navigation
    Given I view the renovation record details page
    And I can see the navigation bar
    When I click on the profile dropdown element that says “Point Shop”
    Then I go to the points shop page

  Scenario: AC3 - Ticket & Point Display
    When I go to the points shop page
    Then I can see my current balance of points and tickets displayed on the page

  Scenario: AC4 - Theme & Ticket Tabs
    When I go to the points shop page
    Then I can see two tabs for different purchasable elements labelled  “Themes” and “Tickets”

  Scenario: AC6 - Tickets Purchase Display
    Given I go to the points shop page
    When I click on the “Tickets” tab
    Then I can see a reusable purchasable option to buy more tickets to gamble with

  Scenario Outline: AC5 - See themes displayed
    Given the points shop contains a theme with properties <name> <price> <image>
    And the points shop contains a theme with properties <name2> <price2> <image2>
    And I go to the points shop page
    When I click on the “Themes” tab
    Then I can see a range of one-time purchasable colour themes with names <name> and <name2>

    Examples:
      | name         | price | image                    | name2    | price2 | image2               |
      | "Deep Ocean" | 50    | "/images/Deep Ocean.png" | "Carrot" | 100    | "/images/Carrot.png" |

  Scenario: AC7 - Buy Button
    Given I go to the points shop page
    When I see any purchasable item
    Then I can see a buy button for that item

  Scenario: AC9 - Enforce one time purchasability
    Given the points shop contains a theme with properties "Default2" 0 "/images/Default.png"
    And I go to the points shop page
    When I purchase a one time purchasable item
    Then I can no longer buy that item again

  Scenario Outline: AC13 - See theme in profile once bought
    Given the points shop contains a theme with properties <name> 0 <image path>
    And I have purchased a colour theme with name <name>
    When I go to my profile page,
    Then I can see the colour theme with image <image path>

    Examples:
      | name      | image path           |
      | "Carrot2" | "/images/Carrot.png" |
      | "Snow"    | "/images/Snow.png"   |

  Scenario Outline: AC14 - Equip theme button exists
    Given the points shop contains a theme with properties <name> 0 "/images/Carrot.png"
    And I have purchased a colour theme with name <name>
    When I go to my profile page,
    Then I can see a button to equip the colour theme

    Examples:
      | name      |
      | "Carrot3" |
      | "Snow2"   |

  Scenario Outline: AC16 - Color theme is applied to pages
    Given the points shop contains a theme with properties "Royal" 0 "/images/Carrot.png"
    And I have purchased a colour theme with name "Royal"
    And I have a renovation record
    When I equip the theme "Royal"
    And I GET the page "<url>"
    And the model contains the active theme
    Examples:
      | url                                         |
      | /main                                       |
      | /renovation/new/{uid}                       |
      | /renovation/all/{uid}                       |
      | /profile/{uid}/edit-profile                 |
      | /profile/edit-profile/update-password/{uid} |
      | /renovation/{uid}/view/{renovationId}       |
      | /renovation/{uid}/edit/{renovationId}       |
      | /shop/{uid}                                 |
      | /notifications                              |

  Scenario: AC17 - Buying tickets
    Given I go to the points shop page
    And I have enough points for a ticket
    When I purchase a ticket
    Then I see that my ticket amount has been updated