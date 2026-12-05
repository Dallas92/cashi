package com.cashi.feew.controller

object FeeApiExamples {
    const val REQUEST = """{
  "transaction_id": "txn_001",
  "amount": 1000,
  "asset": "USD",
  "asset_type": "FIAT",
  "type": "Mobile Top Up"
}"""

    const val RESPONSE = """{
  "transaction_id": "txn_001",
  "amount": 1000.00,
  "asset": "USD",
  "asset_type": "FIAT",
  "type": "Mobile Top Up",
  "fee": 1.50,
  "state": "SETTLED - PENDING FEE",
  "rate": 0.0015,
  "created_at": "2023-08-30 15:42:17.610059",
  "description": "Standard fee rate of 0.15%"
}"""
}
