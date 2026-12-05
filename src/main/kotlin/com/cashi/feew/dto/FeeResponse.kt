package com.cashi.feew.dto

import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeConstants
import com.cashi.feew.model.FeeResult
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionState
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class FeeResponse(
    val transactionId: String,
    val amount: BigDecimal,
    val asset: String,
    val assetType: AssetType,
    val type: String,
    val fee: BigDecimal,
    val state: String,
    val rate: BigDecimal,
    val createdAt: String,
    val description: String,
) {
    companion object {
        private val CREATED_AT_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS").withZone(ZoneOffset.UTC)

        fun of(
            transaction: FeeTransaction,
            result: FeeResult,
            state: TransactionState,
            createdAt: Instant,
        ) = FeeResponse(
            transactionId = transaction.transactionId,
            amount = transaction.amount.setScale(FeeConstants.DECIMAL_PLACES),
            asset = transaction.asset,
            assetType = transaction.assetType,
            type = transaction.type.displayName,
            fee = result.fee,
            state = state.displayName,
            rate = result.rate,
            createdAt = CREATED_AT_FORMAT.format(createdAt),
            description = result.description,
        )
    }
}
