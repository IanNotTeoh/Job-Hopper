Feature: View job details

  Background:
    Given I am logged in as a user with a renovation that has a job

  Scenario: AC1 - Clicking on a job must take you to a page with its details
    Given I am on the jobs tab of my renovation
    And the renovation has at least one job
    When I click on a job
    Then I am taken to the details page of that job

  Scenario: AC2 - You can see all info associated to a job on the details page
    Given I am on the job details page
    Then I can see the job name, job rooms, icon, due date, location and optionally an image, if supplied

  Scenario: AC3 - You must be able to see who owns the job
    Given I am on the job details page
    Then I can see the name and the icon of the user who the job belongs to

  Scenario: AC4 - You should be able to see the edit button if you are the owner of the job
    Given I am on the job details page
    When I am the owner of the job
    Then I can see an ‘Edit’ button that brings me to a form for editing the job

  Scenario: AC5 - Relevant information should be shown on each job card within a renovation
    Given I am on the jobs tab of my renovation
    And the renovation has at least one job
    Then I can see a list of my jobs each showing an image (or a default one if missing), the job name, due date, and an icon