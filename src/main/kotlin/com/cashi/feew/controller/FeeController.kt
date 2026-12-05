package com.cashi.feew.controller

import com.cashi.feew.dto.FeeRequest
import com.cashi.feew.dto.FeeResponse
import com.cashi.feew.model.TransactionState
import com.cashi.feew.service.FeeCalculatorService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.time.Clock

@RestController
class FeeController(
    private val feeCalculatorService: FeeCalculatorService,
    private val clock: Clock,
) {
    @PostMapping("/transaction/fee")
    fun calculateFee(
        @Valid @RequestBody request: FeeRequest,
    ): FeeResponse {
        val transaction = request.toFeeTransaction()
        val result = feeCalculatorService.calculate(transaction)
        return FeeResponse.of(transaction, result, TransactionState.SETTLED_PENDING_FEE, clock.instant())
    }
}
