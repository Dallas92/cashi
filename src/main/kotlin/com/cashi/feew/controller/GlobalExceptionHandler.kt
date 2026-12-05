package com.cashi.feew.controller

import com.cashi.feew.dto.ErrorDetail
import com.cashi.feew.dto.ErrorResponse
import com.cashi.feew.exception.AmountTooLargeException
import com.cashi.feew.exception.AssetTypeMismatchException
import com.cashi.feew.exception.FeeWorkflowFailedException
import com.cashi.feew.exception.FeeWorkflowUnavailableException
import com.cashi.feew.exception.InvalidAmountException
import com.cashi.feew.exception.InvalidAmountPrecisionException
import com.cashi.feew.exception.TransactionConflictException
import com.cashi.feew.exception.UnsupportedTransactionTypeException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val details =
            ex.bindingResult.fieldErrors.map {
                ErrorDetail(toSnakeCase(it.field), it.defaultMessage ?: "invalid value")
            }
        return ResponseEntity.badRequest().body(ErrorResponse(VALIDATION_ERROR, "Request validation failed", details))
    }

    @ExceptionHandler(
        InvalidAmountException::class,
        InvalidAmountPrecisionException::class,
        AmountTooLargeException::class,
    )
    fun handleInvalidAmount(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> =
        ResponseEntity.badRequest().body(
            ErrorResponse(
                VALIDATION_ERROR,
                "Request validation failed",
                listOf(ErrorDetail("amount", ex.message ?: "")),
            ),
        )

    @ExceptionHandler(AssetTypeMismatchException::class)
    fun handleAssetTypeMismatch(ex: AssetTypeMismatchException): ResponseEntity<ErrorResponse> =
        ResponseEntity.badRequest().body(
            ErrorResponse(
                VALIDATION_ERROR,
                "Request validation failed",
                listOf(
                    ErrorDetail(
                        "asset_type",
                        ex.message ?: "",
                    ),
                ),
            ),
        )

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(): ResponseEntity<ErrorResponse> =
        ResponseEntity.badRequest().body(
            ErrorResponse("MALFORMED_REQUEST", "Request body is missing, malformed or has an invalid value"),
        )

    @ExceptionHandler(UnsupportedTransactionTypeException::class)
    fun handleUnsupportedType(ex: UnsupportedTransactionTypeException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(
            ErrorResponse("UNSUPPORTED_TRANSACTION_TYPE", ex.message ?: "Unsupported transaction type"),
        )

    @ExceptionHandler(TransactionConflictException::class)
    fun handleConflict(ex: TransactionConflictException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.CONFLICT).body(
            ErrorResponse("TRANSACTION_CONFLICT", ex.message ?: "Transaction already processed with different details"),
        )

    @ExceptionHandler(FeeWorkflowUnavailableException::class)
    fun handleWorkflowUnavailable(ex: FeeWorkflowUnavailableException): ResponseEntity<ErrorResponse> {
        log.error("Fee workflow unavailable", ex)
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
            ErrorResponse("WORKFLOW_UNAVAILABLE", "The fee workflow is not available, try again later"),
        )
    }

    @ExceptionHandler(FeeWorkflowFailedException::class)
    fun handleWorkflowFailed(ex: FeeWorkflowFailedException): ResponseEntity<ErrorResponse> {
        log.error("Fee workflow failed", ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ErrorResponse("WORKFLOW_FAILED", "The fee workflow could not process the transaction"),
        )
    }

    private fun toSnakeCase(name: String) = name.replace(Regex("([a-z0-9])([A-Z])"), "$1_$2").lowercase()

    private companion object {
        const val VALIDATION_ERROR = "VALIDATION_ERROR"
    }
}
