package com.cashi.feew.model

import java.math.RoundingMode

enum class AssetType(
    val feeScale: Int,
) {
    FIAT(2),
    CRYPTO(2),
    ;

    companion object {
        val ROUNDING_MODE: RoundingMode = RoundingMode.HALF_UP
    }
}
