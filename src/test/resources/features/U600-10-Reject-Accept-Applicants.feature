@reject-accept-applicant
Feature: Reject Accept Applicants

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job
    And the job is posted
    And someone has applied for my job
    And I am on the job details page

  Scenario: AC1 - Buttons for accepting and rejecting
    When I click on the view applicants tab
    Then I can see buttons on each applicant's entry for accepting or rejecting each one

  Scenario: AC2 - Shows reject confirmation popup
    When I click the reject button for an applicant
    Then I can see a confirmation popup asking me whether I want to reject their application
    And I can see reject and cancel buttons

  Scenario: AC3 - Reject applicant
    Given I click the reject button for an applicant
    When I click the reject button as confirmation
    Then the popup is closed
    And the applicant is removed from the list of applicants

  Scenario: AC4 - Cancel reject
    Given I click the reject button for an applicant
    When I click the cancel button on reject confirmation
    Then the popup is closed
    And the remaining applicants stay in the list of applicants

  Scenario: AC5 - Accept applicant
    When I click the approve button for an applicant
    Then I can see a confirmation popup asking me whether I want to accept their application
    And I can see accept and cancel buttons

  Scenario: AC6 - Applicant highlighted when accepted
    Given the job still needs more workers
    When I click the approve button for an applicant
    And I click the accept button as confirmation
    Then the popup is closed
    And the accepted worker is highlighted as selected in the applicants list

  Scenario: AC7 - Cancel accept
    Given I click the approve button for an applicant
    When I click the cancel button on approve confirmation
    Then the popup is closed
    And the remaining applicants stay in the list of applicants

  Scenario: AC8 - Workers needed
    Given I am on the job details page
    Then I can see a number telling me how many workers are still needed for the posted job on the application tab.

  Scenario: AC9 - Workers needed decrease when worker accepted
    Given I am on the job details page
    When I click the accept button as confirmation
    Then the number of workers requested (that is displayed on the View Applicants tab and the posted job) is reduced by 1.

  Scenario: AC10 - Job full rest applicants not shown
    Given there is an existing job posted by another user
    When I press the accept button for an applicant
    And The job has fulfilled the required workers
    Then The rest of the applicants are not shown on the list of applicants

  Scenario: AC12 - Cancel accept
    Given I click the approve button for an applicant
    And I click the accept button as confirmation
    Then I can see details of workers assigned to the job

  Scenario: AC13 - Job full cannot apply
    Given That I am viewing the details page for another user’s posted job
    When The job has fulfilled the required workers
    Then I cannot apply for the job.

