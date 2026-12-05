package com.cashi.feew.model

import java.math.BigDecimal
import java.math.RoundingMode

object FeeConstants {
    const val DECIMAL_PLACES = 2
    val MAX_AMOUNT: BigDecimal = BigDecimal("1000000000")
    val ROUNDING_MODE: RoundingMode = RoundingMode.HALF_UP
}
