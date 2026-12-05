package com.cashi.feew.dto

import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeCalculation
import com.cashi.feew.model.FeeConstants
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionState
import com.cashi.feew.model.TransactionType
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.annotation.JsonNaming
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class FeeResponse(
    val transactionId: String,
    val amount: BigDecimal,
    val asset: Asset,
    val assetType: AssetType,
    val type: TransactionType,
    val fee: BigDecimal,
    val state: TransactionState,
    val rate: BigDecimal,
    val createdAt: String,
    val description: String,
) {
    companion object {
        private val CREATED_AT_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS").withZone(ZoneOffset.UTC)

        fun of(
            transaction: FeeTransaction,
            calculation: FeeCalculation,
            createdAt: Instant,
            state: TransactionState,
        ) = FeeResponse(
            transactionId = transaction.transactionId,
            amount = transaction.amount.setScale(FeeConstants.DECIMAL_PLACES),
            asset = transaction.asset,
            assetType = transaction.assetType,
            type = transaction.type,
            fee = calculation.fee,
            state = state,
            rate = calculation.rate,
            createdAt = CREATED_AT_FORMAT.format(createdAt),
            description = calculation.description,
        )
    }
}
