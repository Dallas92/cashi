package com.cashi.feew.controller

import com.cashi.feew.dto.FeeRequest
import com.cashi.feew.dto.FeeResponse
import com.cashi.feew.model.TransactionState
import com.cashi.feew.service.FeeCalculatorService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/fee")
class FeeController(
    private val feeCalculatorService: FeeCalculatorService,
) {
    @PostMapping("/calculate")
    fun calculateFee(
        @Valid @RequestBody request: FeeRequest,
    ): FeeResponse {
        val transaction = request.toFeeTransaction()
        val calculation = feeCalculatorService.calculate(transaction)
        return FeeResponse.of(transaction, calculation, TransactionState.SETTLED_PENDING_FEE)
    }
}
