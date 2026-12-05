package com.cashi.feew.exception

class TransactionConflictException(
    transactionId: String,
) : RuntimeException("Transaction $transactionId was already processed with different details")
