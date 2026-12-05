package com.cashi.feew.restate

import com.cashi.feew.exception.AmountTooLargeException
import com.cashi.feew.exception.AssetTypeMismatchException
import com.cashi.feew.exception.InvalidAmountException
import com.cashi.feew.exception.InvalidAmountPrecisionException
import com.cashi.feew.exception.UnsupportedTransactionTypeException
import com.cashi.feew.model.TransactionState
import com.cashi.feew.service.FeeCalculatorService
import com.cashi.feew.service.FeeChargeService
import com.cashi.feew.service.FeeTransactionService
import dev.restate.sdk.annotation.Workflow
import dev.restate.sdk.common.TerminalException
import dev.restate.sdk.kotlin.runBlock
import dev.restate.sdk.springboot.RestateWorkflow

@RestateWorkflow
class FeeWorkflow(
    private val calculator: FeeCalculatorService,
    private val chargeService: FeeChargeService,
    private val transactionService: FeeTransactionService,
) {
    @Workflow
    suspend fun run(request: FeeWorkflowRequest): FeeWorkflowResult {
        val transaction = request.toFeeTransaction()

        val existing =
            runBlock("find-existing") {
                ExistingFee(
                    transactionService.find(request.transactionId)?.let {
                        FeeWorkflowResult.of(it, chargeService.referenceFor(request.transactionId))
                    },
                )
            }
        existing.result?.let { return it }

        val calculation =
            runBlock("calculate") {
                try {
                    FeeCalculationSnapshot.of(calculator.calculate(transaction))
                } catch (e: InvalidAmountException) {
                    throw TerminalException(400, e.message)
                } catch (e: InvalidAmountPrecisionException) {
                    throw TerminalException(400, e.message)
                } catch (e: AmountTooLargeException) {
                    throw TerminalException(400, e.message)
                } catch (e: AssetTypeMismatchException) {
                    throw TerminalException(400, e.message)
                } catch (e: UnsupportedTransactionTypeException) {
                    throw TerminalException(400, e.message)
                }
            }

        val chargeReference = runBlock("charge") { chargeService.charge(request.transactionId, calculation.fee) }

        return runBlock("record") {
            val entity =
                transactionService.record(
                    transaction,
                    calculation.toFeeCalculation(),
                    TransactionState.SETTLED_PENDING_FEE,
                )
            FeeWorkflowResult.of(entity, chargeReference)
        }
    }
}
