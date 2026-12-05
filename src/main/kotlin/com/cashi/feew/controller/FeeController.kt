package com.cashi.feew.controller

import com.cashi.feew.dto.FeeRequest
import com.cashi.feew.dto.FeeResponse
import com.cashi.feew.model.TransactionState
import com.cashi.feew.service.FeeCalculatorService
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.RestController

/** The endpoint mapping, validation and Swagger documentation are declared in [FeeApi]. */
@RestController
class FeeController(
    private val feeCalculatorService: FeeCalculatorService,
) : FeeApi {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun calculateFee(request: FeeRequest): FeeResponse {
        val transaction = request.toFeeTransaction()
        log.info(
            "Calculating fee for transaction {} of type {}",
            transaction.transactionId,
            transaction.type.displayName,
        )
        val calculation = feeCalculatorService.calculate(transaction)
        log.info("Calculated fee {} for transaction {}", calculation.fee, transaction.transactionId)
        return FeeResponse.of(transaction, calculation, TransactionState.SETTLED_PENDING_FEE)
    }
}
