package com.cashi.feew.model

import java.math.BigDecimal

data class FeeResult(
    val fee: BigDecimal,
    val rate: BigDecimal,
    val description: String,
)
