package com.cashi.feew.controller

import com.cashi.feew.dto.ErrorResponse
import com.cashi.feew.dto.FeeRequest
import com.cashi.feew.dto.FeeResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import io.swagger.v3.oas.annotations.parameters.RequestBody as SwaggerRequestBody

@Tag(name = "Fees")
interface FeeApi {
    @Operation(
        summary = "Calculate the fee for a transaction",
        description =
            "Validates the transaction and returns the calculated fee. Nothing is stored yet. " +
                "The amount can have at most 2 decimal places.",
    )
    @SwaggerRequestBody(
        content = [
            Content(
                schema = Schema(implementation = FeeRequest::class),
                examples = [ExampleObject(name = "Mobile Top Up", value = REQUEST_EXAMPLE)],
            ),
        ],
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Fee calculated",
            content = [
                Content(
                    schema = Schema(implementation = FeeResponse::class),
                    examples = [ExampleObject(name = "Mobile Top Up", value = RESPONSE_EXAMPLE)],
                ),
            ],
        ),
        ApiResponse(
            responseCode = "400",
            description = "Invalid or malformed request",
            content = [Content(schema = Schema(implementation = ErrorResponse::class))],
        ),
        ApiResponse(
            responseCode = "401",
            description = "Missing or wrong basic authentication credentials",
            content = [Content(schema = Schema(implementation = ErrorResponse::class))],
        ),
        ApiResponse(
            responseCode = "409",
            description = "The transaction_id was already processed with different details",
            content = [Content(schema = Schema(implementation = ErrorResponse::class))],
        ),
        ApiResponse(
            responseCode = "503",
            description = "The fee workflow (Restate) is unavailable or did not answer in time",
            content = [Content(schema = Schema(implementation = ErrorResponse::class))],
        ),
    )
    @PostMapping("/transaction/fee")
    fun calculateFee(
        @Valid @RequestBody request: FeeRequest,
    ): FeeResponse

    companion object {
        const val REQUEST_EXAMPLE = """{
  "transaction_id": "txn_001",
  "amount": 1000,
  "asset": "USD",
  "asset_type": "FIAT",
  "type": "Mobile Top Up"
}"""

        const val RESPONSE_EXAMPLE = """{
  "transaction_id": "txn_001",
  "amount": 1000.00,
  "asset": "USD",
  "asset_type": "FIAT",
  "type": "Mobile Top Up",
  "fee": 1.50,
  "state": "SETTLED - PENDING FEE",
  "rate": 0.0015,
  "created_at": "2023-08-30 15:42:17.610059",
  "description": "Standard fee rate of 0.15%"
}"""
    }
}
