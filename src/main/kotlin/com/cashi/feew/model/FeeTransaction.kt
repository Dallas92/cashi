package com.cashi.feew.model

import java.math.BigDecimal

data class FeeTransaction(
    val transactionId: String,
    val amount: BigDecimal,
    val asset: Asset,
    val assetType: AssetType,
    val type: TransactionType,
)
