@point-shop-personalisation
Feature: Point Shop Personalisation

  Background:
    Given I am logged in as a user
    Given I view the renovation record details page

    Scenario: Point Shop Navigation
      Given I can see the navigation bar
      When I click on the profile dropdown element that says “Point Shop”
      Then I am taken to a points shop page.
