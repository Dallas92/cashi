package com.cashi.feew.restate

import com.cashi.feew.model.TransactionState
import kotlinx.serialization.Serializable

@Serializable
data class FeeWorkflowResult(
    val transaction: FeeWorkflowRequest,
    val calculation: FeeCalculationSnapshot,
    val chargeReference: String,
    val state: TransactionState,
)
