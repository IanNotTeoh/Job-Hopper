Feature: Post job

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job


  Scenario Outline: AC4
  Given I have supplied a <Suburb> for a job location
  When the <Suburb> contains non-valid characters
  Then an error message "Suburb contains invalid characters." displays and the form is not saved.

    Examples:
      | Suburb      |
      | "@Selwyn"   |
      | "(&^%^(&^%" |
      | "$elwyn"    |