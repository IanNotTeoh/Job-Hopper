@points-economy
Feature: Points economy system

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job

 Scenario Outline: AC3 - NotEnoughPoints
    Given I am on the job posting form for my job
    And I have supplied a point value <Point Value> and a requested number of people <Number of Workers> for the form, as well as a valid location
    And the total points that the job would give out is greater than the amount of points I have
    When I try to verify the job I want to post
    Then an error message tells me that "You do not have enough points"
    Examples:
      | Point Value | Number of Workers |
      | 5           | 11                |
      | 100           | 9               |
      | 56          | 1                 |
      | 1           | 51                |

  Scenario Outline: AC4 - Points spent when posting a Job
    Given I am on the job posting form for my job
    And I have supplied a point value <Point Value> and a requested number of people <Number of Workers> for the form, as well as a valid location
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
    Given I have a posted job
    And there is a worker for my job
    When I mark the job as 'completed'
    Then the worker receives the amount of points owed to them by my job

  Scenario: AC6 - Points rewarded to jobOwner on completion
    Given I have a posted job
    And there is a worker for my job
    And I still haven't complete the number of requested workers
    When I mark the job as 'completed'
    Then the worker receives the amount of points owed to them by my job
    And the owner gets refunded the points not used
