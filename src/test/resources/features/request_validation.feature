Feature: Request validation
  As an API client
  I want clear errors for bad requests
  So that I can fix them, and so that nothing is charged for an invalid transaction

  Background:
    Given a service client with valid credentials

  Scenario Outline: A request with an invalid value is rejected and nothing is charged
    When the client submits this transaction:
      | transaction_id | amount   | asset   | asset_type   | type          |
      | txn_bad        | <amount> | <asset> | <asset_type> | Mobile Top Up |
    Then the response status is 400
    And the error is "VALIDATION_ERROR"
    And the error names the field "<field>"
    And 0 fee records are stored for transaction "txn_bad"
    And the fee was charged 0 times

    Examples:
      | amount     | asset | asset_type | field      |
      | 0          | USD   | FIAT       | amount     |
      | -5         | USD   | FIAT       | amount     |
      | 10.005     | USD   | FIAT       | amount     |
      | 0.00000001 | BTC   | CRYPTO     | amount     |
      | 1000000000.01 | USD | FIAT      | amount     |
      | 99999999999999999999 | USD | FIAT | amount   |
      | 100        | BTC   | FIAT       | asset_type |
      | 100        | USD   | CRYPTO     | asset_type |

  Scenario Outline: A request with an unknown or badly written value is malformed
    When the client submits this transaction:
      | transaction_id | amount | asset   | asset_type   | type   |
      | txn_bad        | 100    | <asset> | <asset_type> | <type> |
    Then the response status is 400
    And the error is "MALFORMED_REQUEST"

    Examples:
      | asset | asset_type | type          |
      | XYZ   | FIAT       | Mobile Top Up |
      | usd   | FIAT       | Mobile Top Up |
      | USD   | GOLD       | Mobile Top Up |
      | USD   | FIAT       | Wire Transfer |
      | USD   | FIAT       | mobile top up |

  Scenario: A request that is not JSON is malformed
    When the client submits this body:
      """
      {not json
      """
    Then the response status is 400
    And the error is "MALFORMED_REQUEST"

  Scenario: A request without a transaction id names the missing field
    When the client submits this body:
      """
      {"amount": 100, "asset": "USD", "asset_type": "FIAT", "type": "Mobile Top Up"}
      """
    Then the response status is 400
    And the error is "VALIDATION_ERROR"
    And the error names the field "transaction_id"
