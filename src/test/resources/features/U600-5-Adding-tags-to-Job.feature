@job-tags
Feature: Add Tags To Job

  Background:
    Given I am logged in as a user
    And I have a renovation record
    And the renovation record has a job

  Scenario Outline: AC1 - Existing tags are suggested when typing in the tag search bar
    And the tags <Tags> exists
    When I am on the job details page
    And I start typing <Tag Search String> into the tag field
    Then then there is auto completion showing the existing tags <Autocomplete Result> that match my input.
    Examples:
      | Tags                       | Tag Search String | Autocomplete Result        |
      | "pipework, ripe, fish"     | "ipe"             | "pipework, ripe"           |
      | "door, doorframe, doormat" | "doo"             | "door, doorframe, doormat" |
      | "roof, gutter, drain"      | "x"               | ""                         |

  Scenario Outline: AC2 - Tags must contain letters
    When I want to add the tag <Tag>
    Then I see an error message "tags must contain letters"
    Examples:
      | Tag    |
      | "1234" |
      | "@!#"  |
      | "🏆"   |
      | "__"   |
      | "   "  |

  Scenario: AC3 - See job's tags
    And the tags "tag1" exists
    And the job has the tags "tag1"
    When I am on the job details page
    Then I can see that the job has the tags "tag1"

  Scenario: AC4 - Add Tags to job
    When I see the autocomplete suggestions and click the suggestion "tag 1"
    Then I can see that the job has the tags "tag 1"

  Scenario: AC5 - Job cannot have more than 5 tags
    And the job already has five tags
    When I want to add the tag "sixth tag"
    Then I see an error message "Cannot add over 5 tags to a job"

  Scenario: Sub AC6 - Tag is stored in lowercase
    When I want to add the tag "UPPERCASE"
    Then I can see that the job has the tags "uppercase"

  Scenario Outline: AC7 - Matching tags are case insensitive.
    And the tags <Tags> exists
    When I am on the job details page
    And I start typing <Tag Search String> into the tag field
    Then then there is auto completion showing the existing tags <Autocomplete Result> that match my input.
    Examples:
      | Tags                         | Tag Search String | Autocomplete Result          |
      | "bathroom, bathtub, balcony" | "Ba"              | "bathroom, bathtub, balcony" |
      | "electrical, wiring, plug"   | "PLUG"            | "plug"                       |
      | "tiles, tile cutter, grout"  | "Tile"            | "tiles, tile cutter"         |

  Scenario: AC8 - Delete tag from Job
    And the job has the tags "tag1"
    When I click on a little x next to the tag "tag1"
    Then the tag "tag1" is removed from the job
    But the tag "tag1" still exists in the database

  Scenario Outline: AC9 - Tag name cannot be longer than 35 characters
    When I want to add the tag <Tag>
    Then I see an error message "Tag name cannot be longer than 35 characters"
    Examples:
      | Tag                                             |
      | "Réaménagement complet de la cuisine moderne"   |
      | "Restauración y rediseño estructural del ático" |
      | "🔥🏠 Extreme Makeover: 💥Home Edition💫💎💡"   |
      | "This tag name is way too long for this form"   |


