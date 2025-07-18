Feature: Add Tags To Job
  Background:
    Given I am logged in as a user
    And I have a renovation record
    And I have a job

  Scenario Outline: AC3 - Can add location consisting of an optional Suburb and required city to a job
    And I try to create a job
    When I supply a valid <Suburb> and valid <City>
    And I click create
    Then the suburb (if provided) and city is saved on the job
    Examples:
      | Suburb      | City            |
      | "Riccarton" | "Christchurch"  |
      | "Usj"       | "Subang Jaya"   |
      | "Hongwoon"  | "Seoul"         |
      | "Kolok"     | "Petaling Jaya" |