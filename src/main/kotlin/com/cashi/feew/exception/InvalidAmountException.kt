package com.cashi.feew.exception

import java.math.BigDecimal

class InvalidAmountException(
    amount: BigDecimal,
) : IllegalArgumentException("Amount must be greater than zero: $amount")
