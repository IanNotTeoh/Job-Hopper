Feature: Edit Renovation Job

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job

  Scenario: AC1 - View all jobs on renovation record details page
    When I view the renovation record details page
    Then I see the list of jobs with name, default image, description and due date

  Scenario: AC2 - Open the edit form for an existing job
    When I click the Edit job button for the job
    Then I see the edit job form pre-filled with current job name and description

  Scenario Outline: AC3 - Successfully edit a job with valid data
    When I submit the edit job form with valid data name <Updated Job>, description <Updated description>, and due date "<Due date>"
    Then I am redirected back to the renovation record details page

    Examples:
      | Updated Job    | Updated description                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    | Due date   |
      | "Updated Job"  | "Updated Job"                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | 30/12/2025 |
      | "Updated Job1" | "Remote work has transformed how companies operate and how employees engage with their roles. Flexibility in location and hours can increase productivity, improve work-life balance, and reduce overhead costs for businesses. However, it also introduces challenges such as maintaining communication, managing time zones, and preserving company culture. Employers must implement clear policies, use effective collaboration tools, and foster trust to ensure that remote work is sustainable and successful." | 29/02/2024 |
      | "Updated Job2" | "This job involves updating the kitchen cabinetry, repainting the walls, and installing modern lighting fixtures"                                                                                                                                                                                                                                                                                                                                                                                                      | 15-01-2026 |
      | "Updated Job3" | "This update is part of a broader home renovation plan designed to modernize the living space before the holiday season."                                                                                                                                                                                                                                                                                                                                                                                              | 9/3/2025   |
      | "Updated Job4" | "It includes removal of old materials, careful prep work, and coordination with electricians and painters to meet the specified timeline."                                                                                                                                                                                                                                                                                                                                                                             | 16.09.2027 |

  Scenario: AC4 - Submit job form with an invalid name
    When I submit the edit job form with invalid name ""
    Then I see an error message "Job name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes"

  Scenario: AC5 - Submit job form with an invalid description
    When I submit the edit job form with description ""
    Then I see an error message "Job description cannot be empty."

  Scenario: AC6 - Error message when description exceeds 512 characters
    When I click the Edit job button for the job
    And I submit the edit job form with name "Updated Job", description of 513 characters, and due date "01/01/2030"
    Then I see an error message "Job description must be 512 characters or less"

  Scenario: AC7 - Character count shows when typing in description field
    When I click the Edit job button for the job
    Then I see a description character counter

  Scenario: AC8 - Only renovation rooms are shown for selection
    When I click the Edit job button for the job
    Then I see only the rooms related to the renovation

  Scenario Outline: AC9 - Submit job form with invalid due date format
    When I submit the edit job form with due date "<Due date>"
    Then I see an error message "Date is not in valid format, DD/MM/YYYY"

    Examples:
      | Due date     |
      | 2025-01-01   |
      | 03.14.2025   |
      | 01/13/2025   |
      | 2025/12/31   |
      | 14 July 2025 |


  Scenario: AC10 - Submit job form with a past due date
    When I submit the edit job form with due date "01/01/2020"
    Then I see an error message "Due date must be in the future"

  Scenario: AC11 - Cancel edit does not update the job
    When I click the Edit job button for the job
    And I click Cancel button
    Then I am redirected back to the renovation record details page
    And the job is not updated