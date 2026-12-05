package com.cashi.feew.dto

import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.annotation.JsonNaming
import java.math.BigDecimal

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class FeeRequest(
    @field:NotBlank
    @field:Size(max = 64)
    val transactionId: String?,
    @field:NotNull
    @field:Positive
    val amount: BigDecimal?,
    @field:NotNull
    val asset: Asset?,
    @field:NotNull
    val assetType: AssetType?,
    @field:NotNull
    val type: TransactionType?,
) {
    fun toFeeTransaction() =
        FeeTransaction(
            transactionId = transactionId!!,
            amount = amount!!,
            asset = asset!!,
            assetType = assetType!!,
            type = type!!,
        )
}
