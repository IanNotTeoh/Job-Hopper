@job-image
Feature: Add Image to Job

  Background:
    Given I am logged in as a user
    And I have a renovation record

  Scenario: AC3 - Only SVG, JPG, PNG files are allowed
    When I try to create a job
    And I submit a file that is not either a png, jpg, or svg
    Then an error message for the image tells me "Image must be of type png, jpg or svg"
    And the job is not saved

  Scenario: AC4 - Job Images must be less than 5MB in size
    When I try to create a job
    And I submit a file that is larger than 5MB
    Then an error message for the image tells me "Image must be less than 5MB"
    And the job is not saved

  Scenario: AC5 - Up to three PNG,JPG, SVG files less than 5MB can be uploaded to a Job.
    When I try to create a job
    And I submit a valid number of valid files
    Then the images is successfully added to the job
    And the job is saved

  Scenario: AC7 - Only up to three images may be uploaded for a job
    When I try to create a job
    And I submit more than three files
    Then an error message for the image tells me "You can upload a maximum of 3 images"
    And the job is not saved