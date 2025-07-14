Feature: Add Image to Job

  Background:
    Given I am logged in as a user with a renovation

  Scenario: AC3 - Only SVG, JPG, PNG files are allowed
    When I create a job
    And I submit a file that is not either a png, jpg, or svg
    Then an error message tells me “Image must be of type png, jpg or svg”
    And the job is not saved
