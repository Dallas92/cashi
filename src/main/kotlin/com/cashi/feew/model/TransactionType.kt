package com.cashi.feew.model

import com.fasterxml.jackson.annotation.JsonValue

enum class TransactionType(
    @get:JsonValue val displayName: String,
) {
    MOBILE_TOP_UP("Mobile Top Up"),
    BILL_PAYMENT("Bill Payment"),
    INTERNATIONAL_TRANSFER("International Transfer"),
}
