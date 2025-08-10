Feature: Marking Jobs as completed

  Background:
    Given I am logged in as a user

  Scenario: AC1 - User can see when a Job is Completed on the Job's details page
    Given there is a posted job
    And that job has been marked as completed
    When I view the details page for that job
    Then I can see an element on the page telling me that the job has been completed

  Scenario: AC1 - Job does not say that it is Completed when it is not
    Given there is a posted job
    And that job has not been marked as completed
    When I view the details page for that job
    Then the page does not say that the job has been completed

  Scenario: AC2 - New Jobs are not marked as Completed when created
    Given I have created a new job with valid information
    When I view the new job's details page
    Then the page does not say that the job has been completed

  Scenario: AC3 - Mark as Completed button
    Given I have a posted job
    And that job has not been marked as completed
    When I view the details page for that job
    Then I see a button that says 'Mark as Completed'

  Scenario: AC4 - Mark as Completed confirmation modal
    Given I am viewing the details page for my non-completed posted job
    And I see a button that says 'Mark as Completed'
    When I click on the 'Mark as Completed' button
    Then I see a confirmation modal asking me if I'm sure about my action
    And I see a confirm button
    And I see a cancel button

  Scenario: AC7 - Confirming modal successfully marks Job as Completed
    Given I am viewing the details page for my non-completed posted job
    And I see a confirmation modal for for my action with a confirm and cancel button
    When I click on the confirm button
    Then the confirmation modal is closed
    And I can see an element on the page telling me that the job has been completed
    And I can no longer see the 'Mark as completed' button on the details page

  Scenario: AC8 - Cancelling modal does not mark Job as Completed
    Given I am viewing the details page for my non-completed posted job
    And I see a confirmation modal for for my action with a confirm and cancel button
    When I click on the cancel button
    Then the confirmation modal is closed
    And the page does not say that the job has been completed