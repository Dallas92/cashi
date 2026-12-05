package com.cashi.feew.service

import com.cashi.feew.exception.InvalidAmountException
import com.cashi.feew.exception.InvalidAmountPrecisionException
import com.cashi.feew.exception.UnsupportedTransactionTypeException
import com.cashi.feew.fee.FeeRule
import com.cashi.feew.model.FeeConstants
import com.cashi.feew.model.FeeResult
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class FeeCalculatorService(
    rules: List<FeeRule>,
) {
    private val rulesByType: Map<TransactionType, FeeRule> = rules.associateBy { it.type }

    fun calculate(transaction: FeeTransaction): FeeResult {
        if (transaction.amount <= BigDecimal.ZERO) throw InvalidAmountException(transaction.amount)
        val maxDecimals = FeeConstants.DECIMAL_PLACES
        if (transaction.amount.stripTrailingZeros().scale() > maxDecimals) {
            throw InvalidAmountPrecisionException(transaction.amount, maxDecimals)
        }
        val rule =
            rulesByType[transaction.type]
                ?: throw UnsupportedTransactionTypeException(transaction.type.displayName)
        return rule.calculate(transaction)
    }
}
