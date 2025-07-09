Feature: Edit Renovation Task

  Background:
    Given I am logged in as a user with renovation tasks

  Scenario: AC1 - View all tasks on renovation record details page
    When I view the renovation record details page
    Then I see the list of tasks with name, default image, description and due date

  Scenario: AC2 - Open the edit form for an existing job
    When I click the Edit job button for the job
    Then I see the edit job form pre-filled with current job name and description

  Scenario: AC3 - Successfully edit a job with valid data
    When I submit the edit job form with valid data name "Updated Task", description "Updated description", and due date "30/12/2025"
    Then I am redirected back to the renovation record details page

  Scenario: AC4 - Submit job form with an invalid name
    When I submit the edit job form with invalid name ""
    Then I see an error message "Task name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes" for the job name

  Scenario: AC5 - Submit job form with an invalid description
    When I submit the edit job form with description ""
    Then I see an error message "Task description cannot be empty." for the job description

  Scenario: AC6 - Error message when description exceeds 512 characters
    When I click the Edit job button for the job
    And I submit the edit job form with name "Updated Task", description of 513 characters, and due date "01/01/2030"
    Then I see an error message "Task description must be 512 characters or less" for the job description

  Scenario: AC7 - Character count shows when typing in description field
    When I click the Edit job button for the job
    Then I see a description character counter

  Scenario: AC8 - Only renovation rooms are shown for selection
    When I click the Edit job button for the job
    Then I see only the rooms related to the renovation

  Scenario: AC9 - Submit job form with invalid due date format
    When I submit the edit job form with due date "31/2025/12"
    Then I see an error message "Date is not in valid format, DD/MM/YYYY" for the due date

  Scenario: AC10 - Submit job form with a past due date
    When I submit the edit job form with due date "01/01/2020"
    Then I see an error message "Due date must be in the future" for the due date

  Scenario: AC11 - Cancel edit does not update the job
    When I click the Edit job button for the job
    And I click Cancel button
    Then I am redirected back to the renovation record details page
    And the job is not updated





