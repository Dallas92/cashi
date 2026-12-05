package com.cashi.feew.restate

import com.cashi.feew.entity.FeeTransactionEntity
import com.cashi.feew.model.TransactionState
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class FeeWorkflowResult(
    val transaction: FeeWorkflowRequest,
    val calculation: FeeCalculationSnapshot,
    @Serializable(with = InstantSerializer::class) val createdAt: Instant,
    val chargeReference: String,
    val state: TransactionState,
) {
    companion object {
        fun of(
            entity: FeeTransactionEntity,
            chargeReference: String,
        ) = FeeWorkflowResult(
            FeeWorkflowRequest(entity.transactionId, entity.amount, entity.asset, entity.assetType, entity.type),
            FeeCalculationSnapshot(entity.fee, entity.rate.stripTrailingZeros(), entity.description),
            entity.createdAt,
            chargeReference,
            entity.state,
        )
    }
}
