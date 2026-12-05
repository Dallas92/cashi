package com.cashi.feew.dto

import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.math.BigDecimal

data class FeeRequest(
    @field:NotBlank
    @field:Size(max = 64)
    val transactionId: String?,
    @field:NotNull
    @field:Positive
    val amount: BigDecimal?,
    @field:NotBlank
    val asset: String?,
    @field:NotNull
    val assetType: AssetType?,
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
