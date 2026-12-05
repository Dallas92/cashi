package com.cashi.feew.service

import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionState
import com.cashi.feew.restate.FeeCalculationSnapshot
import com.cashi.feew.restate.FeeWorkflowRequest
import com.cashi.feew.restate.FeeWorkflowResult
import java.time.Clock

class FakeFeeWorkflowService(
    private val calculator: FeeCalculatorService,
    private val clock: Clock,
) : FeeWorkflowService {
    private val results = mutableMapOf<String, FeeWorkflowResult>()
    var failure: RuntimeException? = null
    var calls = 0

    fun reset() {
        failure = null
        calls = 0
        results.clear()
    }

    override fun process(transaction: FeeTransaction): FeeWorkflowResult {
        calls++
        failure?.let { throw it }
        return results.getOrPut(transaction.transactionId) {
            FeeWorkflowResult(
                FeeWorkflowRequest.of(transaction),
                FeeCalculationSnapshot.of(calculator.calculate(transaction)),
                clock.instant(),
                "charge_${transaction.transactionId}",
                TransactionState.SETTLED_PENDING_FEE,
            )
        }
    }
}
