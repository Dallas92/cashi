package com.cashi.feew.dto

import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeCalculation
import com.cashi.feew.model.FeeConstants
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionState
import io.swagger.v3.oas.annotations.media.Schema
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.annotation.JsonNaming
import java.math.BigDecimal
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class FeeResponse(
    @field:Schema(example = "txn_001")
    val transactionId: String,
    @field:Schema(example = "1000.00")
    val amount: BigDecimal,
    @field:Schema(example = "USD")
    val asset: String,
    @field:Schema(example = "FIAT")
    val assetType: AssetType,
    @field:Schema(example = "Mobile Top Up")
    val type: String,
    @field:Schema(example = "1.50")
    val fee: BigDecimal,
    @field:Schema(example = "SETTLED - PENDING FEE")
    val state: String,
    @field:Schema(example = "0.0015")
    val rate: BigDecimal,
    @field:Schema(example = "2023-08-30 15:42:17.610059")
    val createdAt: String,
    @field:Schema(example = "Standard fee rate of 0.15%")
    val description: String,
) {
    companion object {
        private val CREATED_AT_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS").withZone(ZoneOffset.UTC)

        fun of(
            transaction: FeeTransaction,
            calculation: FeeCalculation,
            state: TransactionState,
        ) = FeeResponse(
            transactionId = transaction.transactionId,
            amount = transaction.amount.setScale(FeeConstants.DECIMAL_PLACES),
            asset = transaction.asset,
            assetType = transaction.assetType,
            type = transaction.type.displayName,
            fee = calculation.fee,
            state = state.displayName,
            rate = calculation.rate,
            createdAt = CREATED_AT_FORMAT.format(calculation.createdAt),
            description = calculation.description,
        )
    }
}
