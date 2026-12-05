package com.cashi.feew.controller

import com.cashi.feew.dto.FeeRequest
import com.cashi.feew.dto.FeeResponse
import com.cashi.feew.exception.TransactionConflictException
import com.cashi.feew.service.FeeCalculatorService
import com.cashi.feew.service.FeeWorkflowService
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.RestController

/** The endpoint mapping, validation and Swagger documentation are declared in [FeeApi]. */
@RestController
class FeeController(
    private val feeCalculatorService: FeeCalculatorService,
    private val feeWorkflowService: FeeWorkflowService,
) : FeeApi {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun calculateFee(request: FeeRequest): FeeResponse {
        val transaction = request.toFeeTransaction()
        log.info(
            "Calculating fee for transaction {} of type {}",
            transaction.transactionId,
            transaction.type.displayName,
        )
        feeCalculatorService.validate(transaction)
        val result = feeWorkflowService.process(transaction)
        if (!result.transaction.sameDetailsAs(transaction)) {
            log.warn("Transaction {} was already processed with different details", transaction.transactionId)
            throw TransactionConflictException(transaction.transactionId)
        }
        log.info("Fee {} charged and recorded for transaction {}", result.calculation.fee, transaction.transactionId)
        return FeeResponse.of(
            result.transaction.toFeeTransaction(),
            result.calculation.toFeeCalculation(),
            result.createdAt,
            result.state,
        )
    }
}
