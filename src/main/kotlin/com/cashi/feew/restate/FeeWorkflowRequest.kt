package com.cashi.feew.restate

import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class FeeWorkflowRequest(
    val transactionId: String,
    @Serializable(with = BigDecimalSerializer::class) val amount: BigDecimal,
    val asset: Asset,
    val assetType: AssetType,
    val type: TransactionType,
) {
    fun toFeeTransaction() = FeeTransaction(transactionId, amount, asset, assetType, type)

    fun sameDetailsAs(transaction: FeeTransaction) =
        transactionId == transaction.transactionId &&
            amount.compareTo(transaction.amount) == 0 &&
            asset == transaction.asset &&
            assetType == transaction.assetType &&
            type == transaction.type

    companion object {
        fun of(transaction: FeeTransaction) =
            FeeWorkflowRequest(
                transaction.transactionId,
                transaction.amount,
                transaction.asset,
                transaction.assetType,
                transaction.type,
            )
    }
}
