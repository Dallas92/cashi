Feature: Idempotency
  As a finance operator
  I want a transaction to be charged and recorded only once
  So that a retry by the caller never charges the fee twice

  Background:
    Given a service client with valid credentials

  Scenario: The same transaction submitted twice is charged once
    When the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_retry      | 1000   | USD   | FIAT       | Mobile Top Up |
    And the client submits the same transaction again
    Then the response status is 200
    And both responses are identical
    And 1 fee record is stored for transaction "txn_retry"
    And the fee was charged 1 time

  Scenario: A transaction is not charged again after Restate has forgotten it
    When the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_late       | 1000   | USD   | FIAT       | Mobile Top Up |
    And Restate forgets the earlier workflows
    And the client submits the same transaction again
    Then the response status is 200
    And both responses are identical
    And 1 fee record is stored for transaction "txn_late"
    And the fee was charged 1 time

  Scenario: Different transactions are each charged
    When the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_first      | 1000   | USD   | FIAT       | Mobile Top Up |
    And the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_second     | 2000   | USD   | FIAT       | Mobile Top Up |
    Then the fee was charged 2 times
    And 1 fee record is stored for transaction "txn_first"
    And 1 fee record is stored for transaction "txn_second"

  Scenario Outline: A transaction id reused with other details is a conflict and nothing changes
    When the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_conflict   | 1000   | USD   | FIAT       | Mobile Top Up |
    And the client submits this transaction:
      | transaction_id | amount   | asset   | asset_type   | type   |
      | txn_conflict   | <amount> | <asset> | <asset_type> | <type> |
    Then the response status is 409
    And the error is "TRANSACTION_CONFLICT"
    And 1 fee record is stored for transaction "txn_conflict"
    And the stored fee for transaction "txn_conflict" is "1.50"
    And the fee was charged 1 time

    Examples:
      | amount | asset | asset_type | type          |
      | 2000   | USD   | FIAT       | Mobile Top Up |
      | 1000   | EUR   | FIAT       | Mobile Top Up |
      | 1000   | BTC   | CRYPTO     | Mobile Top Up |
      | 1000   | USD   | FIAT       | Bill Payment  |

  Scenario: The same details written differently are not a conflict
    When the client submits this transaction:
      | transaction_id | amount | asset | asset_type | type          |
      | txn_format     | 1000   | USD   | FIAT       | Mobile Top Up |
    And the client submits this transaction:
      | transaction_id | amount  | asset | asset_type | type          |
      | txn_format     | 1000.00 | USD   | FIAT       | Mobile Top Up |
    Then the response status is 200
    And both responses are identical
    And the fee was charged 1 time
