package com.cashi.feew.restate

import com.cashi.feew.model.FeeCalculation
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.Instant

@Serializable
data class FeeCalculationSnapshot(
    @Serializable(with = BigDecimalSerializer::class) val fee: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class) val rate: BigDecimal,
    val description: String,
    @Serializable(with = InstantSerializer::class) val createdAt: Instant,
) {
    fun toFeeCalculation() = FeeCalculation(fee, rate, description, createdAt)

    companion object {
        fun of(calculation: FeeCalculation) =
            FeeCalculationSnapshot(calculation.fee, calculation.rate, calculation.description, calculation.createdAt)
    }
}
