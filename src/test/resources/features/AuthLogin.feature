Feature: User Authentication via AuthController

  Scenario: Successful login
    Given a user with username "Bob.Johnson" and password "X4d8mV1qWp" is registered
    When I send a POST request to "/api/v1/auth/login" with the body:
    """
    {
      "username": "Bob.Johnson",
      "password": "X4d8mV1qWp"
    }
    """
    Then I receive an HTTP response with status code 200
    And the response body contains "token"

  Scenario: Failed login due to incorrect credentials
    Given a user with username "Bob.Johnson" is registered
    When I send a POST request to "/api/v1/auth/login" with the body:
    """
    {
      "username": "Bob.Johnson",
      "password": "v3gew3p"
    }
    """
    Then I receive an HTTP response with status code 401

  Scenario: Failed login due to user being blocked
    Given a user with username "Bob.Johnson" is blocked
    When I send a POST request to "/api/v1/auth/login" with the body:
    """
    {
      "username": "Bob.Johnson",
      "password": "X4d8mV1qWp"
    }
    """
    Then I receive an HTTP response with status code 429
    And the response body contains "You are blocked, try it later"