Feature: Post job

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job

Scenario: AC2
  Given I created a job and I am viewing its profile
  When  I click on the “Post Job” button
  Then I am asked to provide the number of people wanted for the job,the point value of the job,location

  Scenario: AC3
    Given I created a job and I am viewing its profile
    When  I click on the “Post Job” button
    And complete the form with correct values and click next and post job
   Then the job should be successfully marked as "Posted"


  Scenario Outline: AC4
  Given I have supplied a <Suburb> for a job location
  When the <Suburb> contains non-valid characters
  Then an error message "Suburb contains invalid characters." displays and the form is not saved.

    Examples:
      | Suburb      |
      | "@Sdelwyn"   |
      | "(&^%^(&^%" |
      | "$elwyn"    |

  Scenario Outline: AC13 - job posting location defaults to job location
    Given the job to post already has a city <city> and suburb <suburb>
    When I navigate to the job posting form
    Then the job posting location will be defaulted and prefilled to the job's city <city> and suburb <suburb>
    Examples:
      | city | suburb |
      | "Christchurch" | "Ilam" |
      |"blah blach wah" | "slay" |
      |"BeachCity" | "Water" |
      |"PurplePlaza" | "JE" |
