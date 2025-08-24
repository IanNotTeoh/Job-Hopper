@job-location
Feature: Add Location to Job

  Background:
    Given I am logged in as a user
    And I have a renovation record

  Scenario Outline: AC3 - Can add location consisting of an optional Suburb and required city to a job
    And I try to create a job
    When I supply a valid suburb <Suburb> and valid city <City>
    And I click create
    Then the suburb (if provided) and city is saved on the job
    Examples:
      | Suburb      | City            |
      | "Riccarton" | "Christchurch"  |
      | "Usj"       | "Subang Jaya"   |
      | "Hongwoon"  | "Seoul"         |
      | "Kolok"     | "Petaling Jaya" |

  Scenario Outline: AC4 - prepopulating job location fields from the renovation record location
    And I add valid location with suburb <Suburb> and city <City>
    When I navigate to the add job form
    Then the job contains the suburb <Suburb> and the city <City> of the job’s renovation record by default.
    Examples:
      | Suburb      | City           |
      | "Riccarton" | "Christchurch" |
      | "Holmewood" | "Pingle"       |
      | "Popland"   | "Tobiko"       |
      | "Popeyes"   | "Gurty"        |

  Scenario Outline: AC5 - Raising error when suburb is supplied but not city
    Given I try to create a job
    When I supply a valid suburb <Suburb> but no city
    And I click create
    Then I see an error message "City cannot be empty"
    And the job is not saved
    Examples:
      | Suburb      |
      | "Riccarton" |
      | "Sumner"    |
      | "Hongwoon"  |
      | "Kolok"     |
      | "영통구"       |

  Scenario Outline: AC6 - Raising error when suburb is invalid
    Given I try to create a job
    When I supply an invalid suburb <Suburb> and a valid city <City>
    And I click create
    Then I see an error message "Suburb contains invalid characters."
    And the job is not saved
    Examples:
      | Suburb       | City            |
      | "Riccarton!" | "Christchurch"  |
      | "Us_j"       | "Subang Jaya"   |
      | "Hong\"woon" | "Seoul"         |
      | "Kolo©"      | "Petaling Jaya" |
      | "~영통구"       | "도시"            |

  Scenario Outline: AC7 - Raising error when city is invalid
    Given I try to create a job
    When I supply a valid suburb <Suburb> and an invalid city <City>
    And I click create
    Then I see an error message "City contains invalid characters."
    And the job is not saved
    Examples:
      | Suburb      | City             |
      | "Riccarton" | "Christchurch!"  |
      | "Usj"       | "Subang_Jaya"    |
      | "Hongwoon"  | "Seo\"ul"        |
      | "Kolo"      | "Petaling🐃Jaya" |
      | "영통구"       | "도시~"            |

