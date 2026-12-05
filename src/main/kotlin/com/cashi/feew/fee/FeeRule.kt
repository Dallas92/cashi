package com.cashi.feew.fee

import com.cashi.feew.model.FeeResult
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType

interface FeeRule {
    val type: TransactionType

    fun calculate(transaction: FeeTransaction): FeeResult
}
