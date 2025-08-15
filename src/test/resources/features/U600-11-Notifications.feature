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

  Scenario: AC7 - Groupings of notifications
    Given I have notifications
    When I am on the notifications page
    Then I see my notifications grouped under clear labels such as "Today", "Yesterday" or "Older"

  Scenario: AC8 - Owner receives notifications on new applicant
    When another user applies to my job
    Then I receive a notification of the application
    And the applicant is subscribed to the job

  Scenario: AC8 - Applicant receives acceptance notification
    And I have already applied for a job
    When the owner accepts me for the job
    Then I receive a notification telling me I got accepted

  Scenario: AC8 - Applicant receives rejection notification
    And I have already applied for a job
    When the owner rejects me for the job
    Then I receive a notification telling me I got rejected
    And I am no longer subscribed to the job posting