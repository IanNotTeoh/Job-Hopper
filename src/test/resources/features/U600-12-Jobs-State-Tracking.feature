@mark-completed
Feature: Marking Jobs as completed

  Background:
    Given I am logged in as a user

  Scenario: AC1 - New Jobs are not marked as Completed when created
    Given I have created a new job with valid information
    When I view the details page for that job
    Then the page does not say that the job has been completed

  Scenario: AC2 - Mark as Completed button
    Given I have a posted job
    And that job has not been marked as completed
    When I view the details page for that job
    Then I see a button that says 'Mark as Completed'

  Scenario: AC4 - Completed Jobs are non-browsable
    Given there is an existing job posted by another user
    And that job has been marked as completed
    When I navigate to the browse jobs page
    Then the completed job does not appear on the browse jobs page

  Scenario: AC5 -
    Given there is an existing job posted by another user
    And I am viewing the details page for my non-completed posted job
    And I see a confirmation modal for my action with a confirm and cancel button
    When I click on the button for confirming that I want to mark my job as complete
    Then each worker receives an email notification about the job completion
    And there is a notification in their notification center

  Scenario: AC6 - Confirming modal successfully marks Job as Completed
    Given I am viewing the details page for my non-completed posted job
    And I see a confirmation modal for my action with a confirm and cancel button
    When I click on the button for confirming that I want to mark my job as complete
    Then I can see an element on the page telling me that the job has been completed
    And I can no longer see the 'Mark as Completed' button on the details page

  Scenario: AC6 - Job completeness is visible to other users
    Given there is an existing job posted by another user
    And that job has been marked as completed
    When I view the details page for that other user's job
    Then I can see an element on the page telling me that the job has been completed
