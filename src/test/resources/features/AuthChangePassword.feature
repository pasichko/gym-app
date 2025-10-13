Feature: Change User Password

  Background:
    Given users with usernames "Bob.Johnson" and "Alice.Wonderland" exist

  Scenario: Successful password change by an authenticated user
    Given user "Bob.Johnson" is authenticated
    When a user sends a PUT request to "/api/v1/auth/change-password" with the body:
      """
      {
        "username": "Bob.Johnson",
        "oldPassword": "X4d8mV1qWp",
        "newPassword": "H1d8DV1qWp"
      }
      """
    Then the server should return status 200 OK
    And the authServiceImpl should call the changePassword method with data for user "Bob.Johnson"

  Scenario: Attempt to change the password for another user
    Given user "Alice.Wonderland" is authenticated
    When a user sends a PUT request to "/api/v1/auth/change-password" with the body:
      """
      {
        "username": "Bob.Johnson",
        "oldPassword": "X4d8mV1qWp",
        "newPassword": "H1d8DV1qWp"
      }
      """
    Then the server should return status 403 Forbidden
    And the authServiceImpl should not call the changePassword method