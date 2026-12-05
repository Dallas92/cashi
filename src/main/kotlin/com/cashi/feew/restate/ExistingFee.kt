package com.cashi.feew.restate

import kotlinx.serialization.Serializable

@Serializable
data class ExistingFee(
    val result: FeeWorkflowResult?,
)
