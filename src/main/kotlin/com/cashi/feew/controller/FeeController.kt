package com.cashi.feew.controller

import com.cashi.feew.dto.FeeRequest
import com.cashi.feew.dto.FeeResponse
import com.cashi.feew.model.TransactionState
import com.cashi.feew.service.FeeCalculatorService
import org.springframework.web.bind.annotation.RestController

/** The endpoint mapping, validation and Swagger documentation are declared in [FeeApi]. */
@RestController
class FeeController(
    private val feeCalculatorService: FeeCalculatorService,
) : FeeApi {
    override fun calculateFee(request: FeeRequest): FeeResponse {
        val transaction = request.toFeeTransaction()
        val calculation = feeCalculatorService.calculate(transaction)
        return FeeResponse.of(transaction, calculation, TransactionState.SETTLED_PENDING_FEE)
    }
}
