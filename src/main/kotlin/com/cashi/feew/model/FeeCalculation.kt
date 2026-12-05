package com.cashi.feew.model

import java.math.BigDecimal
import java.time.Instant

data class FeeCalculation(
    val fee: BigDecimal,
    val rate: BigDecimal,
    val description: String,
    val createdAt: Instant,
)
