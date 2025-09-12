@view-applicants
Feature: View Applicants

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job

  Scenario: AC1.1 - View tab for "View Applicants" for my posted jobs
    Given the job is posted
    When I am on the job details page
    Then I see a view applicants tab

  Scenario: AC1.2 - View tab for "View Applicants" for my posted jobs
    When I am on the job details page
    Then I cannot see a view applicants tab

  Scenario: AC2 - View list of applicants
    Given the job is posted
    And someone has applied for my job
    When I am on the job details page
    And I click on the view applicants tab
    Then I can see the applicant information and their application message if they provided one

  Scenario: AC3 -view applicants profile
    Given the job is posted
    And someone has applied for my job
    When I am on the job details page
    And I click on the applicant’s information that is not me
    Then I am taken to the applicant’s profile page without being able to edit it

  Scenario: AC4 -view applicants profile
    Given the job is posted
    And someone has applied for my job
    When I am on the job details page
    And I click on the applicant’s information that is not me
    Then I am taken to the applicant’s profile page with a button to return to the job’s “View Applicants” section

  Scenario: AC5 - Fallback message for no applicants is displayed
    Given the job is posted
    When there are no applicants for my job
    And I am on the job details page
    And I click on the view applicants tab
    Then a message saying that there are no applicants are shown.

  Scenario: AC6 - Applicants are sorted by most recent
    Given the job is posted
    And multiple people have applied for my job
    When I am on the job details page
    And I click on the view applicants tab
    Then I can see the applicant are sorted by most recent