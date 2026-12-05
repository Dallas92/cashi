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
