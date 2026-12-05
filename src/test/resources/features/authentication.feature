Feature: Authentication
  As the owner of the service
  I want only callers with valid credentials to get fees calculated
  So that other services can use the API safely

  Scenario: A caller without credentials is rejected
    Given a service client without credentials
    When the client submits the sample request from the challenge
    Then the response status is 401
    And the error is "UNAUTHORIZED"
    And 0 fee records are stored for transaction "txn_001"
    And the fee was charged 0 times

  Scenario: A caller with the wrong password is rejected
    Given a service client with wrong credentials
    When the client submits the sample request from the challenge
    Then the response status is 401
    And the error is "UNAUTHORIZED"
    And 0 fee records are stored for transaction "txn_001"

  Scenario: A caller with valid credentials is accepted
    Given a service client with valid credentials
    When the client submits the sample request from the challenge
    Then the response status is 200
