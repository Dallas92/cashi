package com.cashi.feew.controller

import com.cashi.feew.dto.ErrorResponse
import com.cashi.feew.dto.FeeRequest
import com.cashi.feew.dto.FeeResponse
import com.cashi.feew.model.TransactionState
import com.cashi.feew.service.FeeCalculatorService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
@Tag(name = "Fees")
class FeeController(
    private val feeCalculatorService: FeeCalculatorService,
) {
    @Operation(
        summary = "Calculate the fee for a transaction",
        description = "Validates the transaction and returns the calculated fee. Nothing is stored yet.",
    )
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Fee calculated"),
        ApiResponse(
            responseCode = "400",
            description = "Invalid or malformed request",
            content = [Content(schema = Schema(implementation = ErrorResponse::class))],
        ),
        ApiResponse(
            responseCode = "422",
            description = "Unsupported transaction type",
            content = [Content(schema = Schema(implementation = ErrorResponse::class))],
        ),
    )
    @PostMapping("/transaction/fee")
    fun calculateFee(
        @Valid @RequestBody request: FeeRequest,
    ): FeeResponse {
        val transaction = request.toFeeTransaction()
        val calculation = feeCalculatorService.calculate(transaction)
        return FeeResponse.of(transaction, calculation, TransactionState.SETTLED_PENDING_FEE)
    }
}
