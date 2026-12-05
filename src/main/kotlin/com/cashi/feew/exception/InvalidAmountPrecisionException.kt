package com.cashi.feew.exception

import java.math.BigDecimal

class InvalidAmountPrecisionException(
    amount: BigDecimal,
    maxDecimals: Int,
) : IllegalArgumentException("Amount $amount has more than $maxDecimals decimal places")
