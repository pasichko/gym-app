Feature: Update trainer profile

  Scenario: Successfully update trainer profile
    Given a trainer with username "Bob.Johnson" and first namee "Bob" exists
    And I am authenticated as the trainerr "Bob.Johnson"
    When I send a PUT request to "/api/v1/trainers/Bob.Johnson" with the following bodyy:
      """
      {
        "firstName": "Robert",
        "lastName": "Johnson",
        "specId": 2,
        "isActive": true
      }
      """
    Then the response status code should bee 200
    And the response body should contain the updated first name "Robert" and last namee "Johnson"

  Scenario: Attempt to update another trainer's profile
    Given a trainer with username "Alice.Smith" and first namee "Alice" exists
    And I am authenticated as the trainerr "Bob.Johnson"
    When I send a PUT request to "/api/v1/trainers/Alice.Smith" with the following bodyy:
      """
      {
        "firstName": "Hacker",
        "lastName": "Man"
      }
      """
    Then the response status code should bee 403

