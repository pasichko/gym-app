Feature: Trainee Registration via AuthController

  Scenario: Successful trainee registration
    Given a trainee registration request with firstName "Vlad", lastName "Vladov", dateOfBirth "05/12/1990" and address "Kyiv, Ukraine"
    When I send a POST request to "/api/v1/auth/registration/trainee" with the body:
    """
    {
      "firstName": "Vlad",
      "lastName": "Vladov",
      "dateOfBirth": "05/12/1990",
      "address": "Kyiv, Ukraine"
    }
    """
    Then I receive an HTTP response with status code 200
    And the response body contains "username"
    And the response body contains "password"

  Scenario: Registration fails due to missing first name
    Given a trainee registration request with firstName "", lastName "Vladov", dateOfBirth "05/12/1990" and address "Kyiv, Ukraine"
    When I send a POST request to "/api/v1/auth/registration/trainee" with the body:
    """
    {
      "lastName": "Vladov",
      "dateOfBirth": "05/12/1990",
      "address": "Kyiv, Ukraine"
    }
    """
    Then I receive an HTTP response with status code 400
    And the response body contains "Missing firstName"
