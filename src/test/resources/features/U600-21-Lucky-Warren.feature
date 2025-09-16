@lucky-warren

Feature: Lucky Warren

Background:
  Given I am logged in as a user

Scenario: AC1 - Loading lucky warren page
  Given I am on the Rabbit Hole page
  When I click on the Lucky Warren game card
  Then I can see my current ticket and point balance

Scenario: AC18 - Loading lucky warren page
  Given I am on the Rabbit Hole page
  When I click on the Lucky Warren game card
  Then I am taken to the Lucky Warren page