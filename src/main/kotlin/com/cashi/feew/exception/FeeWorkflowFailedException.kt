package com.cashi.feew.exception

class FeeWorkflowFailedException(
    message: String,
    cause: Throwable,
) : RuntimeException(message, cause)
