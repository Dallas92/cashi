package com.cashi.feew.model

import java.math.BigDecimal

data class FeeTransaction(
    val transactionId: String,
    val amount: BigDecimal,
    val asset: String,
    val assetType: AssetType,
    val type: TransactionType,
)
