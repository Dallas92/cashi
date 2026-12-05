package com.cashi.feew.exception

class UnsupportedTransactionTypeException(
    type: String,
) : RuntimeException("Unsupported transaction type: $type")
