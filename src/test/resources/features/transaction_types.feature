Feature: Transaction types
  As a product owner
  I want each kind of transaction to be charged its own fee
  So that the service charges the right fee for every kind of transaction

  Background:
    Given a service client with valid credentials

  Scenario Outline: Each transaction type is charged its own rate
    When the client submits this transaction:
      | transaction_id | amount   | asset | asset_type | type   |
      | <id>           | <amount> | USD   | FIAT       | <type> |
    Then the response status is 200
    And the fee is "<fee>"
    And the rate is "<rate>"
    And the description is "<description>"
    And the stored fee for transaction "<id>" is "<fee>"

    Examples:
      | id         | type                   | amount | fee   | rate   | description                 |
      | txn_top_up | Mobile Top Up          | 1000   | 1.50  | 0.0015 | Standard fee rate of 0.15%  |
      | txn_bill   | Bill Payment           | 1000   | 2.50  | 0.0025 | Standard fee rate of 0.25%  |
      | txn_intl   | International Transfer | 1000   | 15.00 | 0.015  | Premium fee rate of 1.5%    |

  Scenario: A transaction type that is not offered is still rejected
    When the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_unknown    | 1000   | USD   | FIAT       | Wire Transfer |
    Then the response status is 400
    And the error is "MALFORMED_REQUEST"
    And 0 fee records are stored for transaction "txn_unknown"
