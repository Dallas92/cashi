package com.cashi.feew.dto

import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.annotation.JsonNaming
import java.math.BigDecimal

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class FeeRequest(
    @field:Schema(description = "Unique id of the transaction", example = "txn_001")
    @field:NotBlank
    @field:Size(max = 64)
    val transactionId: String?,
    @field:Schema(description = "Amount, at most 2 decimal places", example = "1000")
    @field:NotNull
    @field:Positive
    val amount: BigDecimal?,
    @field:Schema(description = "Asset code", example = "USD")
    @field:NotBlank
    val asset: String?,
    @field:Schema(description = "Asset type", example = "FIAT")
    @field:NotNull
    val assetType: AssetType?,
    @field:Schema(description = "Transaction type", example = "Mobile Top Up")
    @field:NotBlank
    val type: String?,
) {
    fun toFeeTransaction() =
        FeeTransaction(
            transactionId = transactionId!!,
            amount = amount!!,
            asset = asset!!,
            assetType = assetType!!,
            type = TransactionType.fromDisplayName(type!!),
        )
}
