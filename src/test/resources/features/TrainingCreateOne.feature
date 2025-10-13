Feature: Create new training

  Scenario: Successfully create a training
    Given a traineeee with username "Alice.Smith" exists
    And a trainerrr with username "Bob.Johnson" exists
    And I ammm authenticated as "Alice.Smith"
    When I senddd a POST request to "/api/v1/trainings" with body:
      """
      {
        "traineeUsername": "Alice.Smith",
        "trainerUsername": "Bob.Johnson",
        "name": "Strength Training",
        "date": "10/10/2025",
        "duration": 60
      }
      """
    Then theee response status should be 200
    And theee trainingService should create a training with trainee "Alice.Smith" and trainer "Bob.Johnson"