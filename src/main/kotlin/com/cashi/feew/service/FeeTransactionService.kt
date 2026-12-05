package com.cashi.feew.service

import com.cashi.feew.entity.FeeTransactionEntity
import com.cashi.feew.model.FeeCalculation
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionState
import com.cashi.feew.repository.FeeTransactionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FeeTransactionService(
    private val repository: FeeTransactionRepository,
) {
    @Transactional
    fun record(
        transaction: FeeTransaction,
        calculation: FeeCalculation,
        state: TransactionState,
    ): FeeTransactionEntity =
        repository.findById(transaction.transactionId).orElse(null)
            ?: repository.save(
                FeeTransactionEntity(
                    transactionId = transaction.transactionId,
                    amount = transaction.amount,
                    asset = transaction.asset,
                    assetType = transaction.assetType,
                    type = transaction.type,
                    fee = calculation.fee,
                    rate = calculation.rate,
                    state = state,
                    description = calculation.description,
                    createdAt = calculation.createdAt,
                ),
            )
}
