package com.cashi.feew.service

import com.cashi.feew.exception.AmountTooLargeException
import com.cashi.feew.exception.AssetTypeMismatchException
import com.cashi.feew.exception.InvalidAmountException
import com.cashi.feew.exception.InvalidAmountPrecisionException
import com.cashi.feew.exception.UnsupportedTransactionTypeException
import com.cashi.feew.fee.FeeRule
import com.cashi.feew.model.FeeCalculation
import com.cashi.feew.model.FeeConstants
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class FeeCalculatorService(
    rules: List<FeeRule>,
) {
    private val rulesByType: Map<TransactionType, FeeRule> = rules.associateBy { it.type }

    fun validate(transaction: FeeTransaction) {
        if (transaction.amount <= BigDecimal.ZERO) throw InvalidAmountException(transaction.amount)
        if (transaction.asset.type != transaction.assetType) {
            throw AssetTypeMismatchException(transaction.asset, transaction.assetType)
        }
        val maxDecimals = FeeConstants.DECIMAL_PLACES
        if (transaction.amount.stripTrailingZeros().scale() > maxDecimals) {
            throw InvalidAmountPrecisionException(transaction.amount, maxDecimals)
        }
        if (transaction.amount > FeeConstants.MAX_AMOUNT) {
            throw AmountTooLargeException(transaction.amount, FeeConstants.MAX_AMOUNT)
        }
        if (transaction.type !in rulesByType) throw UnsupportedTransactionTypeException(transaction.type.displayName)
    }

    fun calculate(transaction: FeeTransaction): FeeCalculation {
        validate(transaction)
        val result = rulesByType.getValue(transaction.type).calculate(transaction)
        return FeeCalculation(result.fee, result.rate, result.description)
    }
}
