Feature: Add task to renovation record. I want to record the different tasks that are part of my renovation so
  I can keep track of the progress of my renovation

  Background:
    Given I am logged in with email "testrecords@gmail.com" and password "1234Test!"
    And I have a renovation record "Home Makeover" with rooms "Guest Bedroom" and "Master Bedroom"

  @AC1
  Scenario: AC1 - View add task form from renovation details page
    Given I am on a renovation record details page for a renovation record I own
    When I click the “Add task" button
    Then I see an add task form.
#
#  @AC2
#  Scenario:
#    Given I am on the add task form
#    And I enter a task name "Bedroom Redo", description "Give this bedroom a glowup" and due date "11/3/2030"
#    And I add "Guest Bedroom" and "Master Bedroom"
#    When I click the “Create” button
#    Then a new task is added to the renovation record and I am taken back to the renovation record details page.
#
#  @AC3
#  Scenario:
#    Given I am on the add task form
#    And I enter task name "!3LL0T#^5#!#@,
#    When I click “Create”
#    Then an error message tells me "Task name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes"
#    And the task is not created.
#
#  @AC4
#  Scenario:
#    Given I am on the add task form
#    And I enter an empty, or blank description ""
#    When I click “Create”
#    Then error message tells me “Task description cannot be empty.”
#    And the task is not created.
#
#  @AC5
#  Scenario:
#    Given I am on the add task form
#    And enter a description longer than 512 characters
#    When I click “Create”,
#    Then an error message tells me “Task description must be 512 characters or less”,
#    And the task is not created.
#
#  @AC6
##  Manual Tested
#
#  @AC7
## Manual Tested
#
#  @AC8
#  Scenario:
#    Given I am on the add task form
#    And I enter a due date "65/14/2026" when I click “Create"
#    Then an error message tells me “Date is not in valid format, DD/MM/YYYY”
#    And the task is not created.
#
#  @AC9
#  Scenario:
#    Given I am on the add task form
#    And I enter a due date that is in the past "4/2/2020"
#    When I click “Create”
#    Then an error message tells me “Due date must be in the future”
#    And the task is not created.
#
#  @AC10
#  Scenario:
#    Given I am on the add task form
#    When I click the “Cancel” button
#    Then I am taken back to the renovation record details page, and no task is created.
#
#  @AC11
#  Scenario:
#    Given I am creating or editing a task and I provide a task name longer than 55 characters,
#    Then an error message tells me "Task name cannot be longer than 55 characters", and the form is not saved.