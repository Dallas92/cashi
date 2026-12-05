package com.cashi.feew.exception

class FeeWorkflowUnavailableException(
    message: String,
    cause: Throwable,
) : RuntimeException(message, cause)
