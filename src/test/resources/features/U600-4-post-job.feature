@post-job
Feature: Post job

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job

  Scenario: AC2
    Given I created a job and I am viewing its profile
    When  I navigate to the job posting form
    Then I am asked to provide the number of people wanted for the job,the point value of the job,location

  Scenario: AC3
    Given I created a job and I am viewing its profile
    When  I navigate to the job posting form
    And I enter valid inputs and try to post the job
    Then the job should be successfully marked as "Posted"

  Scenario Outline: AC5
    Given I have supplied a <Suburb> for a job location
    When the suburb contains non-valid characters
    Then an error message "Suburb contains invalid characters." displays and the form is not saved

    Examples:
      | Suburb      |
      | "@Sdelwyn"  |
      | "(&^%^(&^%" |
      | "$elwyn"    |

  Scenario Outline: AC6
    Given I have supplied an invalid input for <Number of workers> number of workers for a job
    When I try to post the job with invalid input
    Then an error message tells me that "Number of people contains invalid characters." and the form is not saved

    Examples:
      | Number of workers |
      | "one"             |
      | "*^%&(^"          |
      | "[]"              |
      | "1.5"             |

  Scenario Outline: AC7
    Given I have supplied an invalid input for <Number of workers> number of workers for a job
    When I try to post the job with invalid input
    Then an error message tells me that "Number of people must be between 1 and 100." and the form is not saved

    Examples:
      | Number of workers |
      | "0"               |
      | "101"             |
      | "500"             |

  Scenario Outline: AC8 - I cannot submit invalid input for point number
    Given I supply an invalid input <Point number> as the number of points
    When I try to post the job with invalid points
    Then an error message tells me that "Number of points contains invalid characters." and the form is not saved

    Examples:
      | Point number |
      | "ten"        |
      | "&^%$"       |
      | "1.5"        |

  Scenario Outline: AC9 - I cannot submit out of bound input for point number
    Given I supply an invalid input <Point number> as the number of points
    When I try to post the job with invalid points
    Then an error message tells me that "Number of points must be between 1 and 100." and the form is not saved

    Examples:
      | Point number |
      | "0"          |
      | "150"        |
      | "1000"       |

  Scenario Outline: AC13 - job posting location defaults to job location
    Given the job to post already has a city <City> and suburb <Suburb>
    When I navigate to the job posting form
    Then the job posting location will be defaulted and prefilled to the job's city <City> and suburb <Suburb>
    And I am unable to edit the job posting location
    Examples:
      | City             | Suburb  |
      | "Christchurch"   | "Ilam"  |
      | "blah blach wah" | "slay"  |
      | "BeachCity"      | "Water" |
      | "PurplePlaza"    | "JE"    |