Feature: Add Tags To Job

  Background:
    Given I am logged in as a user
    And there is an existing job posted by another user

    Scenario:AC1-Access posted Job
      When I navigate to the job posting page
      Then No error message is shown

    Scenario: AC6- validation message
      Given I navigate to the job posting page
      When I submit an application with a message longer than 150 characters
      Then I see an error message in Json "Job application message must not exceed 150 characters."



