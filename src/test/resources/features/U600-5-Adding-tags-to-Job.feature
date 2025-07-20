Feature: Add Tags To Job

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And I have a job

  Scenario: AC1 - Existing tags are suggested when typing in the tag search bar
    And I am on the job details page

