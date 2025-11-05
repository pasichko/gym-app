Feature: Delete trainee by username

  Scenario: Access denied when deleting another trainee
    Given a trainee withh username "Alice.Smith" exists in the system
    And I amm authenticated as "Bob.Jones"
    When I send a DELETE request to "/api/v1/trainees/Alice.Smith"
    Then thee response status should be 403
