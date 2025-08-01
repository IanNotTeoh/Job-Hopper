Feature: Browse Jobs

  Background:
    Given I am logged in as a user

  Scenario: AC1 - Given I am on the main page then I can see a list of jobs that have been posted.
    Given I am on the main page
    Then I can see a list of jobs that have been posted

  Scenario: AC4 - Pagination navigation buttons.
    Given there is more than 10 pages worth of posted jobs
    When I see the paginated list of jobs
    Then I see navigation buttons for accessing pages up to two prior or succeeding the page I am on, as well as the first and last pages

  Scenario Outline: AC5 - Jump to page pagination.
    Given I see the paginated list of jobs
    And there are more than 10 pages
    When I input a page number "<pageNumber>" that is within the range of available pages
    And I confirm that I want to go to that page
    Then I see the list of jobs corresponding to that page

    Examples:
      | pageNumber |
      | 1          |
      | 5          |
      | 10         |

  Scenario Outline: AC6 - Invalid pagination.
    Given I see the paginated list of jobs
    And there are more than 10 pages
    When I input a page number "<invalidPage>" that is outside of the range of available pages
    And I confirm that I want to go to that page
    Then an error message tells me that “The page number is outside the range of available pages”
    And I stay on the page I am currently on

    Examples:
      | invalidPage |
      | -1          |
      | 0           |
      | 999         |

  Scenario: AC8 - Display correct job information.
    Given I am on the main page
    When I can see a list of jobs that have been posted
    Then I should see each job's main image, name, location, due date, number of people needed, posted date, and point value

  Scenario: AC9 - Job card links to Job details page.
    Given I am on the main page
    When I click on a job
    Then I am taken to the job details page

  Scenario: AC10 - Viewer can't alter job details.
    Given that I am on the details page for a job posting that I do not own
    Then I cannot remove the posting
    And I cannot edit the job
    And I cannot perform any other actions that should only be available to the job's owner

  Scenario: AC12 - Expired Jobs aren't browsable.
    Given that a job posting is past its job’s due date
    When a user is viewing posted jobs
    Then that job posting is not visible on the page for browsing job postings
    And that job posting is not visible in search results