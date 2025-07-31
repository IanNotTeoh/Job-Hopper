Feature: Browse Jobs

  Background:
    Given I am logged in as a user

  Scenario: AC1 - Given I am on the main page then I can see a list of jobs that have been posted.
    Given I am on the main page
    Then I can see a list of jobs that have been posted

  Scenario: AC2 - Given I am on the main page then I can see a search bar on the page.
    Given I am on the main page
    Then I can see a search bar on the page

  Scenario Outline: AC3 - Given I enter a search string in the search bar, when I click a search button either labelled “search” or with a magnifying glass icon, then I am shown posted jobs whose name or description include my search value.
    Given I enter a search string "<query>" in the search bar
    When I click a search button either labelled “search” or with a magnifying glass icon
    Then I am shown posted jobs whose name or description include my search value

    Examples:
      | query     |
      | plumbing  |
      | myJob5    |

  Scenario: AC4 - Given that I see the paginated list of jobs, when there are more than 10 pages, then I see a button for accessing the first page, a button for accessing the last page, buttons for accessing at most 2 pages before the page I am currently on, and buttons for accessing at most 2 pages after the page I am currently on.
    Given that I see the paginated list of jobs
    When there are more than 10 pages
    Then I see a button for accessing the first page
    And a button for accessing the last page
    And buttons for accessing at most 2 pages before the page I am currently on
    And buttons for accessing at most 2 pages after the page I am currently on

  Scenario Outline: AC5 - Given that I see the paginated list of jobs, and there are more than 10 pages, when I input a page number that is within the range of available pages, and I confirm that I want to go to that page, then I see the list of jobs corresponding to that page.
    Given that I see the paginated list of jobs
    And there are more than 10 pages
    When I input a page number "<pageNumber>" that is within the range of available pages
    And I confirm that I want to go to that page
    Then I see the list of jobs corresponding to that page

    Examples:
      | pageNumber |
      | 1          |
      | 5          |
      | 10         |

  Scenario Outline: AC6 - Given I see the paginated list of job, and there are more than 10 pages, when I input a page number that is outside of the range of available pages, and I confirm that I want to go to that page, then an error message tells me that “The page number is outside the range of available pages”, and I stay on the page I am currently on.
    Given that I see the paginated list of jobs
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

  Scenario: AC7 - Given that I am logged in, when I am on the Main page, then I can see a search bar for the along with a search button. The search bar for the job postings can only be viewed on the Main page.
    Given I am logged in as a user
    When I am on the Main page
    Then I can see a search bar for the along with a search button
    And the search bar for the job postings can only be viewed on the Main page

  Scenario: AC8 - Given I am on the main page then I should see each job's main image, name, location, due date, number of people needed, posted date, and point value
    Given I am on the main page
    Then I should see each job's main image, name, location, due date, number of people needed, posted date, and point value

  Scenario: AC9 - Given I am on the main page when I click on a job then I am taken to the job details page.
    Given I am on the main page
    When I click on a job
    Then I am taken to the job details page

  Scenario: AC10 - Given that I am on the details page for a job posting that I do not own, then I cannot remove the posting, edit the job, or perform any other actions that should only be available to the job's owner.
    Given that I am on the details page for a job posting that I do not own
    Then I cannot remove the posting
    And I cannot edit the job
    And I cannot perform any other actions that should only be available to the job's owner

  Scenario: AC11 - Given I am viewing the Job Details page for a job that I have I found from a search, when I click a “Back to search results” button, then I see the list of jobs at the exact same page I was before clicking on that job to see its details.
    Given I am viewing the Job Details page for a job that I have I found from a search
    When I click a “Back to search results” button
    Then I see the list of jobs at the exact same page I was before clicking on that job to see its details

  Scenario: AC12 - Given that a job posting is past its job’s due date, when a user is viewing posted jobs, then that job posting is not visible on the page for browsing job postings, including search results.
    Given that a job posting is past its job’s due date
    When a user is viewing posted jobs
    Then that job posting is not visible on the page for browsing job postings
    And that job posting is not visible in search results