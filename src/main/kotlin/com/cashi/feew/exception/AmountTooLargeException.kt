package com.cashi.feew.exception

import java.math.BigDecimal

class AmountTooLargeException(
    amount: BigDecimal,
    maxAmount: BigDecimal,
) : IllegalArgumentException("Amount $amount is above the maximum of ${maxAmount.toPlainString()}")
