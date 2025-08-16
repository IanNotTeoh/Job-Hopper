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
    Then I can see a list of all of my notifications

  Scenario: AC4 - I can see details of each notification
    Given I have notifications
    When I am on the notifications page
    Then A notification includes job image, job title, notification date and the notification message

  Scenario: AC7 - Groupings of notifications
    Given I have notifications
    When I am on the notifications page
    Then I see my notifications grouped under clear labels such as "Today", "Yesterday" or "Older"

  Scenario: AC8 - Owner receives notifications on new applicant
    And I have a renovation record
    And the renovation record has a job
    When I post the job
    And an applicant has applied for the job
    Then the owner receives a notification of the application
    And the applicant is subscribed to the job

  Scenario: AC8 - Applicant receives acceptance notification
    And I have a renovation record
    And the renovation record has a job
    When I post the job
    And an applicant has applied for the job
    And the owner accepts the applicant for the job
    Then the applicant receives a notification telling them they got accepted

  Scenario: AC8 - Applicant receives rejection notification
    And I have a renovation record
    And the renovation record has a job
    When I post the job
    And an applicant has applied for the job
    And the owner rejects the applicant for the job
    Then the applicant receives a notification telling them they got rejected
    And the applicant is no longer subscribed to the job posting
