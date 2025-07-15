Feature:  Edit User Profile

  Scenario: View Edit Profile
    Given I am on my user profile page
    When I click the “Edit” button
    Then I see the edit profile form with all my details prepopulated except my password
