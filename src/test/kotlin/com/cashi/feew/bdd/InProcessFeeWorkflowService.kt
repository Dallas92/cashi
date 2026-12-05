package com.cashi.feew.bdd

import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionState
import com.cashi.feew.restate.FeeCalculationSnapshot
import com.cashi.feew.restate.FeeWorkflowRequest
import com.cashi.feew.restate.FeeWorkflowResult
import com.cashi.feew.service.FeeCalculatorService
import com.cashi.feew.service.FeeChargeService
import com.cashi.feew.service.FeeTransactionService
import com.cashi.feew.service.FeeWorkflowService
import java.util.concurrent.ConcurrentHashMap

class InProcessFeeWorkflowService(
    private val calculator: FeeCalculatorService,
    private val chargeService: FeeChargeService,
    private val transactionService: FeeTransactionService,
) : FeeWorkflowService {
    private val results = ConcurrentHashMap<String, FeeWorkflowResult>()

    fun reset() = results.clear()

    override fun process(transaction: FeeTransaction): FeeWorkflowResult =
        results.computeIfAbsent(transaction.transactionId) {
            val calculation = calculator.calculate(transaction)
            val chargeReference = chargeService.charge(transaction.transactionId, calculation.fee)
            val stored = transactionService.record(transaction, calculation, TransactionState.SETTLED_PENDING_FEE)
            FeeWorkflowResult(
                FeeWorkflowRequest.of(transaction),
                FeeCalculationSnapshot(stored.fee, stored.rate, stored.description, stored.createdAt),
                chargeReference,
                TransactionState.SETTLED_PENDING_FEE,
            )
        }
}
