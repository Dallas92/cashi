Feature: Fee calculation
  As a finance operator
  I want every Mobile Top Up to be charged 0.15% of its amount
  So that the fee is predictable and recorded for each transaction

  Background:
    Given a service client with valid credentials

  Scenario Outline: A Mobile Top Up is charged 0.15%
    When the client submits this transaction:
      | transaction_id | amount   | asset   | asset_type   | type          |
      | <id>           | <amount> | <asset> | <asset_type> | Mobile Top Up |
    Then the response status is 200
    And the fee is "<fee>"
    And the rate is "0.0015"
    And the description is "Standard fee rate of 0.15%"
    And the state is "SETTLED - PENDING FEE"
    And the stored fee for transaction "<id>" is "<fee>"

    Examples:
      | id      | amount  | asset | asset_type | fee  |
      | txn_usd | 1000    | USD   | FIAT       | 1.50 |
      | txn_eur | 1000    | EUR   | FIAT       | 1.50 |
      | txn_btc | 2500.50 | BTC   | CRYPTO     | 3.75 |
      | txn_eth | 100     | ETH   | CRYPTO     | 0.15 |
      | txn_usdt | 100.5  | USDT  | CRYPTO     | 0.15 |

  Scenario: Amounts and fees are shown with two decimals
    When the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_decimals   | 100    | USD   | FIAT       | Mobile Top Up |
    Then the amount is "100.00"
    And the fee is "0.15"

  Scenario: A fee is rounded half up to two decimals
    When the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_rounding   | 10.50  | USD   | FIAT       | Mobile Top Up |
    Then the fee is "0.02"
