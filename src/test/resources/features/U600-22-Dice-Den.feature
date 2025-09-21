@dice-den

Feature: Dice Den

Background:
  Given I am logged in as a user

Scenario: AC6 - Tool tip visible
  When I navigate to the dice den page
  Then I can see an i button that when hovered over has help text explaining how the game works