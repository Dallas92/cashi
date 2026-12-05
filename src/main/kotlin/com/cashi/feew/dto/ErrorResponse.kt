package com.cashi.feew.dto

data class ErrorResponse(
    val error: String,
    val message: String,
    val details: List<ErrorDetail> = emptyList(),
)
