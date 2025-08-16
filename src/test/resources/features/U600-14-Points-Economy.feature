@points-economy
Feature: Points economy system

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job
    And there is an existing job posted by another user

  Scenario Outline: AC4 - Points spent when posting a Job
    Given I am on the job posting form for my job
    And I have supplied a point value <Point Value> and a requested number of people <Number of Workers> for the form
    And the total points that the job would give out is not greater than the amount of points I have
    When I try to post the job
    Then the job is successfully posted
    And the correct number of points are deducted from my total
    Examples:
      | Point Value | Number of Workers |
      | 1           | 11                |
      | 3           | 9                 |
      | 12          | 4                 |
      | 1           | 1                 |
      | 50          | 1                 |
      | 1           | 50                |

  Scenario: AC5 - Points rewarded to workers on completion
    Given I am a worker for a posted job
    When the owner of that job marks the job as 'completed'
    Then I receive the amount of points owed to me by that job
