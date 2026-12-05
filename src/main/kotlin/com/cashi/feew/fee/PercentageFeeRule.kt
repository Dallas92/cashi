package com.cashi.feew.fee

import com.cashi.feew.model.FeeCategory
import com.cashi.feew.model.FeeConstants
import com.cashi.feew.model.FeeResult
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import java.math.BigDecimal

abstract class PercentageFeeRule(
    override val type: TransactionType,
    private val rate: BigDecimal,
    private val category: FeeCategory,
) : FeeRule {
    override fun calculate(transaction: FeeTransaction): FeeResult {
        val fee =
            transaction.amount
                .multiply(rate)
                .setScale(FeeConstants.DECIMAL_PLACES, FeeConstants.ROUNDING_MODE)
        return FeeResult(fee, rate, "${category.label} fee rate of ${percent(rate)}%")
    }

    private fun percent(rate: BigDecimal): String = rate.multiply(BigDecimal(100)).stripTrailingZeros().toPlainString()
}
