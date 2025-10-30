Feature: Get trainee profile

  Scenario: Successfully get trainee profile by username
    Given a trainee with username "Alice.Smith" exists in the system
    And I am authenticated as "Alice.Smith"
    When I send a GET request to "/api/v1/trainees/Alice.Smith"
    Then the response status should be 200
    And the response should contain trainee username "Alice.Smith"

  Scenario: Access denied when getting another trainee profile
    Given a trainee with username "vlad123" exists in the system
    And I am authenticated as "anna777"
    When I send a GET request to "/api/v1/trainees/vlad123"
    Then the response status should be 403
    And the response should contain message "Access denied"
