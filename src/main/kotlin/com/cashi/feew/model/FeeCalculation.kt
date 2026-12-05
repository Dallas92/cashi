package com.cashi.feew.model

import java.math.BigDecimal

data class FeeCalculation(
    val fee: BigDecimal,
    val rate: BigDecimal,
    val description: String,
)
