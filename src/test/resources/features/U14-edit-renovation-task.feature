Feature: Edit Renovation Task

  Background:
    Given I am logged in as a user with renovation tasks

  Scenario: AC1 - View all tasks on renovation record details page
    When I view the renovation record details page
    Then I see the list of tasks with name, default image, description and due date

  Scenario: AC2 - Click “Edit task” button and see pre-populated form
    Given I am viewing the renovation record details page
    When I click the "Edit task" button next to a task named "Sample Task"
    Then I should see the edit task form with all task details pre-populated

  Scenario: AC3 - Submit valid edited task details
    Given I am on the edit task form for task "Sample Task"
    When I enter valid values for name "Updated Task", description "Updated description", room "Kitchen", and due date "25/12/2025"
    And I click the "Submit" button
    Then the task is updated
    And I am taken back to the renovation record details page

  Scenario: AC4 - Submit invalid task name
    Given I am on the edit task form for task "Sample Task"
    When I enter an invalid task name "@InvalidName!"
    And I click "Submit"
    Then I see error message "Task name cannot by empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes"
    And the task is not updated

  Scenario: AC5 - Submit empty task description
    Given I am on the edit task form for task "Sample Task"
    When I enter an empty task description
    And I click "Submit"
    Then I see error message "Task description cannot be empty."
    And the task is not updated

  Scenario: AC6 - Submit description longer than 512 characters
    Given I am on the edit task form for task "Sample Task"
    When I enter a description longer than 512 characters
    And I click "Create"
    Then I see error message "Task description must be 512 characters or less"
    And the task is not updated

  Scenario: AC7 - See character count indicator when typing description
    Given I am on the edit task form for task "Sample Task"
    When I type "Hello world" into the description textbox
    Then I see "11/512" characters indicator

  Scenario: AC8 - Select/unselect rooms only from renovation's existing rooms
    Given I am on the edit task form for task "Sample Task"
    When I select rooms from the list
    Then only rooms belonging to my renovation record are selectable

  Scenario: AC9 - Enter due date in invalid format
    Given I am on the edit task form for task "Sample Task"
    When I enter a due date "2025-12-25"
    And I click "Submit"
    Then I see error message "Date is not in valid format, DD/MM/YYYY"
    And the task is not updated

  Scenario: AC10 - Enter past due date
    Given I am on the edit task form for task "Sample Task"
    When I enter a due date "01/01/2020"
    And I click "Submit"
    Then I see error message "Due date must be in the future"
    And the task is not updated

  Scenario: AC11 - Click cancel button on edit task form
    Given I am on the edit task form for task "Sample Task"
    When I click the "Cancel" button
    Then I am taken back to the renovation record details page
    And the task is not updated
