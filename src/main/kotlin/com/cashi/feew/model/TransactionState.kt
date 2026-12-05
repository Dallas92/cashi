package com.cashi.feew.model

import com.fasterxml.jackson.annotation.JsonValue

enum class TransactionState(
    @get:JsonValue val displayName: String,
) {
    SETTLED_PENDING_FEE("SETTLED - PENDING FEE"),
}
