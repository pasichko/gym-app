Feature: Get trainer profile

  Scenario: Successfully get trainer profile by username
    Given a trainer withh username "Bob.Johnson" exists in the system
    And I am authenticatedd as "Bob.Johnson"
    When I send a GET requestt to "/api/v1/trainers/Bob.Johnson"
    Then the response status shouldd be 200
    And the response shouldd contain trainer first name "Bob" and last name "Johnson"

  Scenario: Access denied when getting another trainer profile
    Given a trainer withh username "vlad123" exists in the system
    And I am authenticatedd as "anna777"
    When I send a GET requestt to "/api/v1/trainers/vlad123"
    Then the response status shouldd be 403
    And the response shouldd contain message "Access denied"