Feature: Challenge sample request
  As a reviewer of the challenge
  I want the sample request from the requirements to give exactly the sample response
  So that I can see the API does what the challenge asks

  Scenario: The sample request from the challenge
    Given a service client with valid credentials
    When the client submits the sample request from the challenge
    Then the response status is 200
    And the response is exactly the sample response from the challenge
    And 1 fee record is stored for transaction "txn_001"
    And the stored state for transaction "txn_001" is "SETTLED - PENDING FEE"
