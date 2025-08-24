@browse-job
Feature: Browse Jobs

  Background:
    Given I am logged in as a user

  Scenario: AC1 - Main page contains posted jobs.
    Given I am on the main page
    Then I can see a list of jobs that have been posted

  Scenario: AC3- get PostedJobs Matching Search
    Given there are many existing jobs posted by another user
    When I am on the main page and enter a search term and click search
    Then I should see all posted jobs whose title or description contains that term

  Scenario: AC4 - Pagination navigation buttons.
    Given there is more than 10 pages worth of posted jobs
    When I see the paginated list of jobs
    Then I see navigation buttons for accessing pages up to two prior or succeeding the page I am on, as well as the first and last pages

  Scenario Outline: AC5 - Jump to page pagination.
    Given I see the paginated list of jobs
    And there is more than 10 pages worth of posted jobs
    When I input a page number "<pageNumber>" that is within the range of available pages
    Then I see the list of jobs corresponding to that page

    Examples:
      | pageNumber |
      | 1          |
      | 5          |
      | 10         |

  Scenario Outline: AC6 - Invalid pagination.
    Given I see the paginated list of jobs
    And there is more than 10 pages worth of posted jobs
    When I input a page number "<invalidPage>" that is outside of the range of available pages
    Then an error message tells me that “The page number is outside the range of available pages”
    And I stay on the page I am currently on

    Examples:
      | invalidPage |
      | 0           |
      | 999         |

  Scenario: AC8 - Display correct job information.
    Given I am on the main page
    And there is a posted job
    When I see the list of posted jobs
    Then I should see each job's main image, name, location, due date, number of people needed, posted date, and point value

  Scenario: AC9 - Displayed job posting leads to details page
    Given I am on the main page
    And there is a posted job
    When I click on a posted job
    Then I am taken to the details page of that job

  Scenario: AC10 - Non-owners cannot alter the job from the details page
    Given I am on the main page
    And there is an existing job posted by another user
    When I click on that other user's posted job
    Then I am not able to see or interact with any elements for changing the posting, such as editing the job
#
  Scenario: AC11 - Return to jobs button exists
    Given I am on the main page
    And there is an existing job posted by another user
    When I click on that other user's posted job
    Then I am taken to the details page of that job
    And I see a button that says 'Return to Posted Jobs'

  Scenario: AC11 - Return to jobs button on details page after browsing
    Given there are many existing jobs posted by another user
    And I am on the job details page after clicking on a browsed job on the main page
    And I see a button that says 'Return to Posted Jobs'
    When I click on the button that says 'Return to Posted Jobs'
    Then I am returned back to the main page on the same page that I was browsing

  Scenario: AC11 - Return to jobs button on details page after searching
    Given there are many existing jobs posted by another user
    And I am on the job details page after clicking on a searched job on the main page
    And I see a button that says 'Return to Posted Jobs'
    When I click on the button that says 'Return to Posted Jobs'
    Then I am returned back to the main page on the same page that I was browsing, and with the same search parameters

  Scenario: AC12 - Expired Jobs aren't browsable.
    Given that a job posting is past its job’s due date
    When I see the list of posted jobs
    Then that job posting is not visible on the page for browsing job postings

  Scenario: AC12 - Expired Jobs aren't searchable.
    Given there are many existing jobs posted by another user
    And At least one job posting has a date in the past (expired)
    When I go to the main page, enter the title of the expired job in the search bar, and click Search
    Then The expired job posting is not displayed in the search results