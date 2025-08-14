@notifications

Feature: Notifications

  Background:
    Given I am logged in as a user

  Scenario: AC2 - Bell icon takes me to the notification page
    When I click the bell icon in the navigation bar
    Then I am taken to a dedicated notification page.

  Scenario: AC3 - I can see my notifications
    Given there is a posted job
    And I have notifications
    When I am on the notifications page
    Then I can see alist of all of my notifications

  Scenario: AC4 - I can see details of each notification
    Given I have notifications
    When I am on the notifications page
    Then A notification includes job image, job title, notification date and the notification message

  Scenario: AC5 - Notification card takes me to its job details page
    Given I am on the notifications page
    When I click on a notification for a job
    Then I am taken to that job's details page.

  Scenario: AC7 - Groupings of notifications
    Given I have notifications
    When I am on the notifications page
    Then I see my notifications grouped under clear labels such as "Today", "Yesterday" or "Older"