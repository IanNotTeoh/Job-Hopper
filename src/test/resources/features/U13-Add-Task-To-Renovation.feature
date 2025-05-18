Feature: Add task to renovation record. I want to record the different tasks that are part of my renovation so
  I can keep track of the progress of my renovation

  Background:
    Given I am logged in with email "testrecords@gmail.com" and password "1234Test!"

  @AC1
  Scenario: AC1 - View add task form from renovation details page
    Given I am on a renovation record details page for a renovation record I own
    When I click the “Add
    Then I see an add task form.

  @AC2
  Scenario:

  @AC3
  Scenario:

  @AC4
  Scenario:

  @AC5
  Scenario:
